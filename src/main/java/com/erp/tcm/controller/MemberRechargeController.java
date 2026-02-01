package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.Member;
import com.erp.tcm.entity.MemberRechargeRecord;
import com.erp.tcm.entity.RevokeRecord;
import com.erp.tcm.entity.User;
import com.erp.tcm.service.*;
import com.erp.tcm.util.WebUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController()
@RequestMapping("/api/recharge")
public class MemberRechargeController {

    @Autowired
    private MemberRechargeRecordService service;

    @Autowired
    private TraceDataService traceDataService;

    @Autowired
    private RevokeRecordService revokeRecordService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private UserService userService;

    @GetMapping()
    public IPage<MemberRechargeRecord> searchMemberRecharge(
            @RequestParam(value = "beginTime", required = false) String beginTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "cardId", required = false) String cardId,
            @RequestParam(value = "likeSearch", required = false) Boolean likeSearch,
            @RequestParam(value = "current") Integer current,
            @RequestParam(value = "pageSize") Integer pageSize) {

        if (! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        final Long beginTimeBin = WebUtils.parseBeginTime(beginTime);
        final Long endTimeBin = WebUtils.parseEndTime(endTime);

        QueryWrapper<MemberRechargeRecord> queryWrapper;
        if (likeSearch == null || likeSearch)
            queryWrapper = new QueryWrapper<MemberRechargeRecord>()
                    .likeLeft(StringUtils.hasText(account), "member_account", account)
                    .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                    .ge("record_time_bin", beginTimeBin)
                    .le("record_time_bin", endTimeBin)
                    .orderByDesc("id");
        else
            queryWrapper = new QueryWrapper<MemberRechargeRecord>()
                    .eq(StringUtils.hasText(account), "member_account", account)
                    .eq(StringUtils.hasText(cardId), "card_id", cardId)
                    .ge("record_time_bin", beginTimeBin)
                    .le("record_time_bin", endTimeBin)
                    .orderByDesc("id");

        IPage<MemberRechargeRecord> iPage = Page.of(current, pageSize);
        return service.page(iPage, queryWrapper);
    }

    @GetMapping("/member")
    public IPage<MemberRechargeRecord> searchMemberRechargeRecord(
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "current") Integer current,
            @RequestParam(value = "pageSize") Integer pageSize) {

        if (! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        final Long beginTimeBin = WebUtils.parseBeginTime("2000-01-01");
        final Long endTimeBin = WebUtils.convertTimeStamp(LocalDateTime.now());

        QueryWrapper<MemberRechargeRecord> queryWrapper = new QueryWrapper<MemberRechargeRecord>()
                .eq(StringUtils.hasText(account), "member_account", account)
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByDesc("id");

        IPage<MemberRechargeRecord> iPage = Page.of(current, pageSize);
        return service.page(iPage, queryWrapper);
    }

    @PostMapping("/revoke")
    public boolean revokeRecharge(
            @RequestParam(value = "currUserAccount") String currUserAccount,
            @RequestParam(value = "currToken") String currToken,
            @RequestParam(value = "id") Long id) {

        if (! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        if (user == null)
            return false;

        QueryWrapper<MemberRechargeRecord> queryWrapper = new QueryWrapper<MemberRechargeRecord>()
                .eq("id", id);

        MemberRechargeRecord memberRechargeRecord = service.getOne(queryWrapper);
        if (memberRechargeRecord == null)
            return false;

        UpdateWrapper<Member> wrapper = new UpdateWrapper<Member>()
                .setSql("balance = balance - " + memberRechargeRecord.getRechargePrice())
                .eq("account", memberRechargeRecord.getMemberAccount());

        memberService.update(null, wrapper);

        LocalDateTime now = LocalDateTime.now();

        RevokeRecord revokeRecord = new RevokeRecord();

        revokeRecord.setMemberAccount(memberRechargeRecord.getMemberAccount());
        revokeRecord.setName(memberRechargeRecord.getName());
        revokeRecord.setBeforeBalance(memberRechargeRecord.getAfterBalance());
        revokeRecord.setAfterBalance(memberRechargeRecord.getBeforeBalance());
        revokeRecord.setCardId(memberRechargeRecord.getCardId());
        revokeRecord.setRevokeType("充值");
        revokeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
        revokeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
        revokeRecord.setOperator(user.getUsername());

        revokeRecordService.save(revokeRecord);

        service.removeById(id);
        return true;
    }
}
