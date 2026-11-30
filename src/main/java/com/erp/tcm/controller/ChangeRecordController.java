package com.erp.tcm.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.ChangeRecord;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.ChangeRecordService;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.service.UserService;
import com.erp.tcm.util.WebUtils;

@RestController
@RequestMapping("/api/change-record")
public class ChangeRecordController {

    @Autowired
    private ChangeRecordService changeRecordService;

    @Autowired
    private TraceDataService traceDataService;

    @Autowired
    private UserService userService;

    @GetMapping()
    public IPage<ChangeRecord> search(
            @RequestParam(value = "beginTime", required = false) String beginTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize){
        if(! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        final Long beginTimeBin = WebUtils.parseBeginTime(beginTime);
        final Long endTimeBin = WebUtils.parseEndTime(endTime);

        QueryWrapper<ChangeRecord> queryWrapper = new QueryWrapper<ChangeRecord>()
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByDesc("id");

        IPage<ChangeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));

        return changeRecordService.page(iPage, queryWrapper);
    }

    @GetMapping("/last")
    public IPage<ChangeRecord> searchLast(
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken){
        if(! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<ChangeRecord> queryWrapper = new QueryWrapper<ChangeRecord>()
                .orderByDesc("id");

        IPage<ChangeRecord> iPage = Page.of(1, 1);

        return changeRecordService.page(iPage, queryWrapper);
    }

    @PutMapping()
    public boolean putMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                             @RequestParam(value = "currToken", required = false) String currToken) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                    .eq("account", currUserAccount);
            User user = userService.getOne(userQueryWrapper);

            if (user == null)
                return false;

            ChangeRecord record = new ChangeRecord();
            final LocalDateTime now = LocalDateTime.now();
            record.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
            record.setRecordTimeBin(WebUtils.convertTimeStamp(now));
            record.setOperator(user.getUsername());

            changeRecordService.save(record);

            return true;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @DeleteMapping()
    public boolean delete(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                          @RequestParam(value = "currToken", required = false) String currToken,
                          @RequestParam(value = "id", required = true) Long id){
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            changeRecordService.removeById(id);
            return true;
        } catch (RuntimeException re) {
            return false;
        }
    }
}
