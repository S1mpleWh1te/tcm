package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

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

        IPage<MemberRechargeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));
        return service.page(iPage, queryWrapper);
    }

    @GetMapping("/member")
    public IPage<MemberRechargeRecord> searchMemberRechargeRecord(
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        if (! CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        final Long beginTimeBin = WebUtils.parseBeginTime("2000-01-01");
        final Long endTimeBin = WebUtils.convertTimeStamp(LocalDateTime.now());

        QueryWrapper<MemberRechargeRecord> queryWrapper = new QueryWrapper<MemberRechargeRecord>()
                .eq(StringUtils.hasText(account), "member_account", account)
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByDesc("id");

        IPage<MemberRechargeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));
        return service.page(iPage, queryWrapper);
    }

    @PostMapping("/revoke")
    @Transactional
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

        MemberRechargeRecord memberRechargeRecord = service.getById(id);
        if (memberRechargeRecord == null || memberRechargeRecord.getRechargePrice() == null)
            return false;

        Member member = lockMember(memberRechargeRecord.getMemberAccount());
        if (member == null)
            return false;

        final BigDecimal beforeBalance = Objects.requireNonNullElse(member.getBalance(), BigDecimal.ZERO);
        final BigDecimal afterBalance = beforeBalance.subtract(memberRechargeRecord.getRechargePrice());
        // 业务规则：会员余额允许为负数；这里只防止结果突破 DECIMAL(16,2) 的下限
        if (afterBalance.compareTo(new BigDecimal("-99999999999999.99")) < 0)
            return false;

        // 先锁会员行再删除流水，避免并发重复撤销把余额加/扣两次
        if (!service.removeById(id))
            return false;

        LocalDateTime now = LocalDateTime.now();

        member.setBalance(afterBalance);
        member.setMtime(now.format(WebUtils.TIME_FORMATTER));
        if (!memberService.updateById(member))
            throw new IllegalStateException("会员余额更新失败");

        RevokeRecord revokeRecord = new RevokeRecord();

        revokeRecord.setMemberAccount(memberRechargeRecord.getMemberAccount());
        revokeRecord.setName(memberRechargeRecord.getName());
        // 记录撤销时真实的余额变化
        revokeRecord.setBeforeBalance(beforeBalance);
        revokeRecord.setAfterBalance(afterBalance);
        revokeRecord.setCardId(memberRechargeRecord.getCardId());
        revokeRecord.setRevokeType("充值");
        revokeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
        revokeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
        revokeRecord.setOperator(user.getUsername());

        revokeRecordService.save(revokeRecord);

        return true;
    }

    private Member lockMember(String account) {
        List<Member> members = memberService.list(new QueryWrapper<Member>()
                .eq("account", account)
                .last("FOR UPDATE"));
        return members.isEmpty() ? null : members.get(0);
    }
}
