package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.controller.vo.UserVO;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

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
            return List.of(convertToVo(userService.getOne(queryWrapper)));
        }

        return userService.list().stream().map(this::convertToVo).toList();
    }

    @PutMapping()
    public boolean putUser(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                           @RequestParam(value = "currToken", required = false) String currToken,
                           @RequestBody User user) {
        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("account", user.getAccount());
            if (userService.getOne(queryWrapper) != null) {
                userService.updateById(user);
            } else {
                userService.save(user);
            }
            return true;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PutMapping("/edit/password")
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

            if(!user.getPassword().equals(oldPassword))
                return false;

            user.setPassword(newPassword);

            userService.updateById(user);
            return true;
        }catch (RuntimeException re) {
            return false;
        }
    }

    @DeleteMapping()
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
                userService.removeById(user);
                return true;
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }

    private UserVO convertToVo(User user) {
        UserVO userResp = new UserVO();
        userResp.setAccount(user.getAccount());
        userResp.setDisplayName(user.getUsername());

        return userResp;
    }
}
