package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.vo.LoginVO;
import com.erp.tcm.entity.TraceData;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController()
@RequestMapping("/api/login")
public class LoginController {

    @Autowired
    private UserService userService;

    @Autowired
    private TraceDataService traceDataService;

    @PostMapping
    @Transactional
    public LoginVO login(@RequestBody(required = false) LoginReq body) {
        LoginVO result = new LoginVO();
        result.setMsg("账号密码不正确");

        if (body == null || !StringUtils.hasText(body.account) || !StringUtils.hasText(body.password))
            return result;

        final String account = body.account.trim();
        final String password = body.password;

        QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                .eq("account", account);
        User user = userService.getOne(queryWrapper);

        // 首次部署且库中还没有任何账号时，自动创建 admin/admin。
        // 原实现创建后没有更新 user 变量，导致首次登录即使成功也返回“账号密码不正确”，
        // 并且没有写 username（NOT NULL）直接 500。
        if (user == null && userService.count() == 0
                && "admin".equals(account) && "admin".equals(password)) {
            User admin = new User();
            admin.setAccount("admin");
            admin.setUsername("admin");
            admin.setPassword("admin");
            try {
                userService.save(admin);
                user = admin;
            } catch (DuplicateKeyException e) {
                // 并发首次登录：另一个请求已经创建成功，重新读取即可
                user = userService.getOne(queryWrapper);
            }
        }

        if (user != null && user.getPassword() != null && user.getPassword().equals(password)) {
            final String uuid = UUID.randomUUID().toString();

            TraceData traceData = new TraceData();
            traceData.setAccount(user.getAccount());
            traceData.setToken(uuid);
            traceDataService.save(traceData);

            result.setMsg("");
            result.setDisplayName(StringUtils.hasText(user.getUsername()) ? user.getUsername() : user.getAccount());
            result.setAccount(user.getAccount());
            result.setToken(uuid);
        }

        return result;
    }

    @PostMapping("/logout")
    public boolean logout(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                          @RequestParam(value = "currToken", required = false) String currToken) {
        if (!StringUtils.hasText(currUserAccount) || !StringUtils.hasText(currToken))
            return false;

        // 只注销当前这一个 token，其它终端仍可继续使用
        return traceDataService.remove(new QueryWrapper<TraceData>()
                .eq("account", currUserAccount)
                .eq("token", currToken));
    }

    @Data
    public static class LoginReq{
        private String account;

        private String password;
    }
}
