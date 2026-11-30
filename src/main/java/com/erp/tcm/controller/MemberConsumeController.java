package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.*;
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
@RequestMapping("/api/consume")
public class MemberConsumeController {

    @Autowired
    private MemberConsumeRecordService service;

    @Autowired
    private TraceDataService traceDataService;

    @Autowired
    private RevokeRecordService revokeRecordService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private UserService userService;

    @GetMapping()
    public IPage<MemberConsumeRecord> searchConsumeRecord(
            @RequestParam(value = "beginTime", required = false) String beginTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "cardId", required = false) String cardId,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "likeSearch", required = false) Boolean likeSearch,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");
        final Long beginTimeBin = WebUtils.parseBeginTime(beginTime);
        final Long endTimeBin = WebUtils.parseEndTime(endTime);

        QueryWrapper<MemberConsumeRecord> queryWrapper;
        if(likeSearch == null || likeSearch)
            queryWrapper = new QueryWrapper<MemberConsumeRecord>()
                .likeLeft(StringUtils.hasText(account), "member_account", account)
                .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByDesc("id");
        else
            queryWrapper = new QueryWrapper<MemberConsumeRecord>()
                    .eq(StringUtils.hasText(account), "member_account", account)
                    .eq(StringUtils.hasText(cardId), "card_id", cardId)
                    .ge("record_time_bin", beginTimeBin)
                    .le("record_time_bin", endTimeBin)
                    .orderByDesc("id");

        IPage<MemberConsumeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));
        return service.page(iPage, queryWrapper);
    }

    @GetMapping("/member")
    public IPage<MemberConsumeRecord> searchConsumeRecordMember(
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");
        final Long beginTimeBin = WebUtils.parseBeginTime("2000-01-01");
        final Long endTimeBin = WebUtils.convertTimeStamp(LocalDateTime.now());

        QueryWrapper<MemberConsumeRecord> queryWrapper = new QueryWrapper<MemberConsumeRecord>()
                .eq(StringUtils.hasText(account), "member_account", account)
                .ge("record_time_bin", beginTimeBin)
                .le("record_time_bin", endTimeBin)
                .orderByDesc("id");

        IPage<MemberConsumeRecord> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));
        return service.page(iPage, queryWrapper);
    }

    @PostMapping("/revoke")
    @Transactional
    public boolean revokeConsume(
            @RequestParam(value = "currUserAccount") String currUserAccount,
            @RequestParam(value = "currToken") String currToken,
            @RequestParam(value = "id") Long id){

        if(!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        if (user == null)
            return false;

        MemberConsumeRecord memberConsumeRecord = service.getById(id);
        if(memberConsumeRecord == null || memberConsumeRecord.getConsumePrice() == null)
            return false;

        Member member = lockMember(memberConsumeRecord.getMemberAccount());
        if (member == null)
            return false;

        // 先锁会员行再删除流水：并发重复撤销时只有第一个请求能删除成功
        if (!service.removeById(id))
            return false;

        final BigDecimal beforeBalance = Objects.requireNonNullElse(member.getBalance(), BigDecimal.ZERO);
        final BigDecimal afterBalance = beforeBalance.add(memberConsumeRecord.getConsumePrice());
        // 撤销消费会把钱加回来，不能突破数据库 DECIMAL(16,2) 的上限
        if (afterBalance.compareTo(new BigDecimal("99999999999999.99")) > 0)
            throw new IllegalStateException("撤销后余额超出上限");

        LocalDateTime now = LocalDateTime.now();

        member.setBalance(afterBalance);
        member.setMtime(now.format(WebUtils.TIME_FORMATTER));
        if (!memberService.updateById(member))
            throw new IllegalStateException("会员余额更新失败");

        RevokeRecord revokeRecord = new RevokeRecord();
        revokeRecord.setMemberAccount(memberConsumeRecord.getMemberAccount());
        revokeRecord.setName(memberConsumeRecord.getName());
        // 记录撤销时真实的余额变化，而不是原消费流水的历史快照
        revokeRecord.setBeforeBalance(beforeBalance);
        revokeRecord.setAfterBalance(afterBalance);
        revokeRecord.setCardId(memberConsumeRecord.getCardId());
        revokeRecord.setRevokeType("消费");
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
