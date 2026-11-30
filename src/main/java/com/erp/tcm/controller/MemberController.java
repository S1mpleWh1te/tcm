package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.controller.vo.ProgramDetail;
import com.erp.tcm.entity.*;
import com.erp.tcm.service.*;
import com.erp.tcm.util.WebUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController()
@RequestMapping("/api/member")
public class MemberController {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999999.99");

    private static final BigDecimal NEG_MAX_AMOUNT = MAX_AMOUNT.negate();

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberConsumeRecordService memberConsumeRecordService;

    @Autowired
    private MemberRechargeRecordService memberRechargeRecordService;

    @Autowired
    private UserService userService;

    @Autowired
    private TraceDataService traceDataService;

    @Autowired
    private ProgramInfoService programInfoService;

    @GetMapping()
    public IPage<Member> searchMember(
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "cardId", required = false) String cardId,
            @RequestParam(value = "asc", required = false) Boolean asc,
            @RequestParam(value = "currUserAccount", required = false) String currUserAccount,
            @RequestParam(value = "currToken", required = false) String currToken,
            @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<Member> queryWrapper;
        if (asc == null || asc) {
            queryWrapper = new QueryWrapper<Member>()
                    .likeLeft(StringUtils.hasText(account), "account", account)
                    .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                    .likeRight(StringUtils.hasText(name), "name", name)
                    .orderByAsc("balance");
        } else {
            queryWrapper = new QueryWrapper<Member>()
                    .likeLeft(StringUtils.hasText(account), "account", account)
                    .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                    .likeRight(StringUtils.hasText(name), "name", name)
                    .orderByDesc("balance");
        }

        IPage<Member> iPage = Page.of(WebUtils.normalizeCurrent(current), WebUtils.normalizePageSize(pageSize));
        return memberService.page(iPage, queryWrapper);
    }

    @PutMapping()
    public boolean putMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                             @RequestParam(value = "currToken", required = false) String currToken,
                             @RequestBody Member member) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (member == null || !StringUtils.hasText(member.getAccount()) || !StringUtils.hasText(member.getName()))
            return false;

        if (member.getBalance() != null && !isValidAmount(member.getBalance(), true))
            return false;

        try {
            final String account = member.getAccount().trim();
            QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                    .eq("account", account);
            final Member oldMember = memberService.getOne(queryWrapper);
            if (oldMember != null) {
                return false;
            }
            final LocalDateTime now = LocalDateTime.now();
            member.setId(null);
            member.setAccount(account);
            member.setName(member.getName().trim());
            member.setCardId(member.getCardId() == null ? null : member.getCardId().trim());
            if (member.getBalance() == null)
                member.setBalance(BigDecimal.ZERO);
            member.setMtime(now.format(WebUtils.TIME_FORMATTER));
            member.setRechargeTime(now.format(WebUtils.TIME_FORMATTER));

            return memberService.save(member);
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PutMapping("/edit")
    @Transactional
    public boolean editMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                              @RequestParam(value = "currToken", required = false) String currToken,
                              @RequestBody Member member) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (member == null || !StringUtils.hasText(member.getAccount()))
            return false;
        if (member.getBalance() != null && !isValidAmount(member.getBalance(), true))
            return false;
        if (member.getName() != null && !StringUtils.hasText(member.getName()))
            return false;

        // 加行锁，避免与消费/充值并发时整行覆盖造成余额丢失更新
        final Member oldMember = lockMember(member.getAccount().trim());
        if (oldMember == null)
            return false;

        final LocalDateTime now = LocalDateTime.now();
        if (member.getName() != null)
            oldMember.setName(member.getName().trim());
        if (member.getBalance() != null) {
            oldMember.setBalance(member.getBalance());
            oldMember.setRechargeTime(now.format(WebUtils.TIME_FORMATTER));
        }
        if (member.getCardId() != null)
            oldMember.setCardId(member.getCardId().trim());
        oldMember.setMtime(now.format(WebUtils.TIME_FORMATTER));

        return memberService.updateById(oldMember);
    }

    @DeleteMapping()
    public boolean deleteMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                                @RequestParam(value = "currToken", required = false) String currToken,
                                @RequestParam(value = "account", required = true) String account) {

        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                    .eq("account", account);
            Member member = memberService.getOne(queryWrapper);
            if (member != null) {
                return memberService.removeById(member);
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PostMapping("/consume")
    @Transactional
    public boolean consume(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                           @RequestParam(value = "currToken", required = false) String currToken,
                           @RequestBody(required = false) MemberConsumeBody consumeBody) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (consumeBody == null || !StringUtils.hasText(consumeBody.getAccount())
                || consumeBody.getSelectPrograms() == null || consumeBody.getSelectPrograms().isEmpty())
            return false;

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        if (user == null)
            return false;

        final String account = consumeBody.getAccount().trim();
        final List<String> programNos = consumeBody.getSelectPrograms().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
        if (programNos.isEmpty())
            return false;

        // 锁住会员行，防止并发消费把余额扣成负数
        final Member member = lockMember(account);
        if (member == null)
            return false;

        final List<ProgramInfo> programs = programInfoService.list(new QueryWrapper<ProgramInfo>()
                .in("program_no", programNos));
        if (programs.size() != programNos.size())
            return false;

        final List<ProgramDetail> details = new ArrayList<>();
        BigDecimal consumePrice = BigDecimal.ZERO;
        for (String programNo : programNos) {
            ProgramInfo programInfo = programs.stream()
                    .filter(p -> programNo.equals(p.getProgramNo()))
                    .findFirst()
                    .orElse(null);
            if (programInfo == null || programInfo.getBalance() == null
                    || !isValidAmount(programInfo.getBalance(), false))
                return false;

            consumePrice = consumePrice.add(programInfo.getBalance());

            ProgramDetail detail = new ProgramDetail();
            detail.setProgramName(programInfo.getProgramName());
            detail.setBalance(programInfo.getBalance());
            details.add(detail);
        }

        if (consumePrice.compareTo(BigDecimal.ZERO) <= 0)
            return false;

        final BigDecimal beforeBalance = Objects.requireNonNullElse(member.getBalance(), BigDecimal.ZERO);
        // 业务规则：会员余额允许为负数（可以先消费后充值），这里不再做余额不足拦截，
        // 但仍要保证结果不会超出数据库 DECIMAL(16,2) 的下限。
        final BigDecimal afterBalance = beforeBalance.subtract(consumePrice);
        if (afterBalance.compareTo(NEG_MAX_AMOUNT) < 0)
            return false;

        final LocalDateTime now = LocalDateTime.now();
        final String detailStr;
        try {
            detailStr = OBJECT_MAPPER.writeValueAsString(details);
        } catch (JsonProcessingException e) {
            return false;
        }

        MemberConsumeRecord consumeRecord = new MemberConsumeRecord();
        consumeRecord.setBeforeBalance(beforeBalance);
        consumeRecord.setConsumePrice(consumePrice);
        consumeRecord.setMemberAccount(account);
        consumeRecord.setName(member.getName());
        consumeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
        consumeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
        consumeRecord.setAfterBalance(afterBalance);
        consumeRecord.setCardId(member.getCardId());
        consumeRecord.setOperator(user.getUsername());
        consumeRecord.setDetail(detailStr);

        try {
            // 先写流水，失败时余额尚未变动，不会出现“扣了钱没流水”
            memberConsumeRecordService.save(consumeRecord);
        } catch (DuplicateKeyException e) {
            return false;
        }

        member.setBalance(afterBalance);
        member.setConsumeTime(now.format(WebUtils.TIME_FORMATTER));
        member.setMtime(now.format(WebUtils.TIME_FORMATTER));
        if (!memberService.updateById(member))
            throw new IllegalStateException("会员余额更新失败");

        return true;
    }

    @PostMapping("/recharge")
    @Transactional
    public boolean recharge(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                            @RequestParam(value = "currToken", required = false) String currToken,
                            @RequestBody(required = false) MemberRechargeBody rechargeBody) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (rechargeBody == null || !StringUtils.hasText(rechargeBody.getAccount())
                || rechargeBody.getRechargePrice() == null)
            return false;

        final BigDecimal rechargePrice = rechargeBody.getRechargePrice();
        if (!isValidAmount(rechargePrice, false) || rechargePrice.compareTo(BigDecimal.ZERO) <= 0)
            return false;

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        if (user == null)
            return false;

        final String account = rechargeBody.getAccount().trim();
        final Member member = lockMember(account);
        if (member == null)
            return false;

        final BigDecimal beforeBalance = Objects.requireNonNullElse(member.getBalance(), BigDecimal.ZERO);
        final BigDecimal afterBalance = beforeBalance.add(rechargePrice);
        if (afterBalance.compareTo(MAX_AMOUNT) > 0)
            return false;

        final LocalDateTime now = LocalDateTime.now();

        MemberRechargeRecord rechargeRecord = new MemberRechargeRecord();
        rechargeRecord.setBeforeBalance(beforeBalance);
        rechargeRecord.setRechargePrice(rechargePrice);
        rechargeRecord.setMemberAccount(account);
        rechargeRecord.setName(member.getName());
        rechargeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
        rechargeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
        rechargeRecord.setAfterBalance(afterBalance);
        rechargeRecord.setCardId(member.getCardId());
        rechargeRecord.setOperator(user.getUsername());

        try {
            memberRechargeRecordService.save(rechargeRecord);
        } catch (DuplicateKeyException e) {
            return false;
        }

        member.setBalance(afterBalance);
        member.setRechargeTime(now.format(WebUtils.TIME_FORMATTER));
        member.setMtime(now.format(WebUtils.TIME_FORMATTER));
        if (!memberService.updateById(member))
            throw new IllegalStateException("会员余额更新失败");

        return true;
    }

    /**
     * 在事务内锁定会员行（SELECT ... FOR UPDATE），保证并发扣款/充值串行执行。
     */
    private Member lockMember(String account) {
        List<Member> members = memberService.list(new QueryWrapper<Member>()
                .eq("account", account)
                .last("FOR UPDATE"));
        return members.isEmpty() ? null : members.get(0);
    }

    /**
     * 校验金额：最多两位小数，且绝对值不超过数据库字段上限。
     *
     * @param allowNegative 是否允许负数（会员余额允许欠费；充值金额、项目价格不允许负数）
     */
    private static boolean isValidAmount(BigDecimal value, boolean allowNegative) {
        if (value == null)
            return false;
        if (!allowNegative && value.compareTo(BigDecimal.ZERO) < 0)
            return false;
        if (value.abs().compareTo(MAX_AMOUNT) > 0)
            return false;
        return value.stripTrailingZeros().scale() <= 2;
    }

    @Data
    public static class MemberConsumeBody {

        private String account;

        private List<String> selectPrograms;

    }

    @Data
    public static class MemberRechargeBody {

        private String account;

        private BigDecimal rechargePrice;

    }
}
