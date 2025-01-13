package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.vo.LoginVO;
import com.erp.tcm.entity.TraceData;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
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
    public LoginVO login( @RequestBody LoginReq body) {
        final String account = body.account;
        final String password = body.password;
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                .eq("account", account);
        LoginVO result = new LoginVO();
        User user = userService.getOne(queryWrapper);

        final String uuid = UUID.randomUUID().toString();
        if(userService.count() == 0 && account.equals("admin") && password.equals("admin")){
            User admin = new User();
            admin.setAccount(account);
            admin.setPassword(password);
            userService.save(admin);

            result.setMsg("");
            result.setDisplayName("admin");
            result.setAccount("admin");
            result.setToken(uuid);
            TraceData traceData = new TraceData();
            traceData.setAccount("admin");
            traceData.setToken(uuid);
            traceDataService.save(traceData);
        }

        if (user != null && user.getPassword().equals(password)) {
            result.setMsg("");
            result.setDisplayName(user.getUsername());
            result.setAccount(user.getAccount());
            result.setToken(uuid);
            TraceData traceData = new TraceData();
            traceData.setAccount(user.getAccount());
            traceData.setToken(uuid);
            traceDataService.save(traceData);
        } else
            result.setMsg("账号密码不正确");
        return result;
    }

    @Data
    public static class LoginReq{
        private String account;

        private String password;
    }
}
