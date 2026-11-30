package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.controller.vo.UserVO;
import com.erp.tcm.entity.TraceData;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController()
@RequestMapping("/api/account")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private TraceDataService traceDataService;

    @GetMapping()
    public List<UserVO> searchUser(@RequestParam(value = "currUserAccount") String currUserAccount,
                                   @RequestParam(value = "currToken") String currToken,
                                   @RequestParam(value = "account", required = false) String account) {
        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (StringUtils.hasText(account)) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("account", account);
            User user = userService.getOne(queryWrapper);
            // 原实现使用 List.of(null) 会抛 NPE，导致查询不存在的账号返回 500
            return user == null ? Collections.emptyList() : List.of(convertToVo(user));
        }

        return userService.list().stream().map(this::convertToVo).toList();
    }

    @PutMapping()
    @Transactional
    public boolean putUser(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                           @RequestParam(value = "currToken", required = false) String currToken,
                           @RequestBody(required = false) User user) {
        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (user == null || !StringUtils.hasText(user.getAccount()))
            return false;

        try {
            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("account", user.getAccount().trim());
            User oldUser = userService.getOne(queryWrapper);
            if (oldUser != null) {
                // 原实现直接 updateById(前端对象)，对象里没有 id，更新实际是空操作却返回 true
                if (StringUtils.hasText(user.getUsername()))
                    oldUser.setUsername(user.getUsername().trim());
                if (StringUtils.hasText(user.getPassword())) {
                    if (!user.getPassword().equals(oldUser.getPassword())) {
                        oldUser.setPassword(user.getPassword());
                        invalidateTokens(oldUser.getAccount());
                    }
                }
                return userService.updateById(oldUser);
            }

            if (!StringUtils.hasText(user.getPassword()))
                return false;
            user.setId(null);
            user.setAccount(user.getAccount().trim());
            user.setUsername(StringUtils.hasText(user.getUsername())
                    ? user.getUsername().trim() : user.getAccount());
            return userService.save(user);
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PutMapping("/edit/password")
    @Transactional
    public boolean editPassword(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                                @RequestParam(value = "currToken", required = false) String currToken,
                                @RequestParam(value = "account") String account,
                                @RequestParam(value = "oldPassword") String oldPassword,
                                @RequestParam(value = "newPassword") String newPassword){
        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try{
            if(!StringUtils.hasText(account) || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword))
                return false;

            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("account", account);

            User user = userService.getOne(queryWrapper);
            if(user == null)
                return false;

            if(!oldPassword.equals(user.getPassword()))
                return false;

            user.setPassword(newPassword);
            if (!userService.updateById(user))
                return false;

            // 改密后让旧 token 立即失效，前端需要重新登录
            invalidateTokens(account);
            return true;
        }catch (RuntimeException re) {
            return false;
        }
    }

    @DeleteMapping()
    @Transactional
    public boolean deleteUser(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                              @RequestParam(value = "currToken", required = false) String currToken,
                              @RequestParam(value = "account", required = true) String account) {
        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("account", account);
            User user = userService.getOne(queryWrapper);
            if (user != null) {
                if (!userService.removeById(user))
                    return false;
                // 账号删除后其 token 不能再继续访问
                invalidateTokens(account);
                return true;
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }

    private void invalidateTokens(String account) {
        traceDataService.remove(new QueryWrapper<TraceData>().eq("account", account));
    }

    private UserVO convertToVo(User user) {
        UserVO userResp = new UserVO();
        userResp.setAccount(user.getAccount());
        userResp.setDisplayName(user.getUsername());
        return userResp;
    }
}
