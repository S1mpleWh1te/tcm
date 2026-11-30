package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.RevokeRecord;
import com.erp.tcm.service.RevokeRecordService;
import com.erp.tcm.service.TraceDataService;
import com.erp.tcm.util.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/revoke")
public class RevokeRecordController {

    @Autowired
    private RevokeRecordService revokeRecordService;

    @Autowired
    private TraceDataService traceDataService;

    @GetMapping()
    public IPage<RevokeRecord> searchRevokeRecord(
            @RequestParam(value = "beginTime", required = false) String beginTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "cardId", required = false) String cardId,
            @RequestParam(value = "revokeType", required = false) String revokeType,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize){

        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        final Long beginTimeBin = WebUtils.parseBeginTime(beginTime);
        final Long endTimeBin = WebUtils.parseEndTime(endTime);

        QueryWrapper<RevokeRecord> queryWrapper = new QueryWrapper<RevokeRecord>()
                .likeLeft(StringUtils.hasText(account), "member_account", account)
                .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                .eq(StringUtils.hasText(revokeType), "revoke_type", revokeType)
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByAsc("id");

        IPage<RevokeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));

        return revokeRecordService.page(iPage, queryWrapper);
    }
}
