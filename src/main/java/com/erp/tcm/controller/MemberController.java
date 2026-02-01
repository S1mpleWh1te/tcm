package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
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
            @RequestParam(value = "current") Integer current,
            @RequestParam(value = "pageSize") Integer pageSize) {

        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");
        QueryWrapper<Member> queryWrapper;
        if(asc == null || asc){
            queryWrapper = new QueryWrapper<Member>()
                    .likeLeft(StringUtils.hasText(account), "account", account)
                    .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                    .likeRight(StringUtils.hasText(name), "name", name)
                    .orderByAsc("balance");
        }else{
            queryWrapper = new QueryWrapper<Member>()
                    .likeLeft(StringUtils.hasText(account), "account", account)
                    .likeLeft(StringUtils.hasText(cardId), "card_id", cardId)
                    .likeRight(StringUtils.hasText(name), "name", name)
                    .orderByDesc("balance");
        }

        IPage<Member> iPage = Page.of(current, pageSize);
        return memberService.page(iPage, queryWrapper);
    }

    @PutMapping()
    public boolean putMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                             @RequestParam(value = "currToken", required = false) String currToken,
                             @RequestBody Member member) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                    .eq("account", member.getAccount());
            final Member oldMember = memberService.getOne(queryWrapper);
            if (oldMember != null) {
                return false;
            }
            final LocalDateTime now = LocalDateTime.now();
            member.setMtime(now.format(WebUtils.TIME_FORMATTER));
            member.setRechargeTime(now.format(WebUtils.TIME_FORMATTER));

            memberService.save(member);

            return true;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PutMapping("/edit")
    public boolean editMember(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                              @RequestParam(value = "currToken", required = false) String currToken,
                              @RequestBody Member member){
        QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                .eq("account", member.getAccount());
        final Member oldMember = memberService.getOne(queryWrapper);
        if(oldMember == null)
            return false;

        final LocalDateTime now = LocalDateTime.now();
        oldMember.setName(member.getName());
        oldMember.setBalance(member.getBalance());
        oldMember.setCardId(member.getCardId());
        oldMember.setMtime(now.format(WebUtils.TIME_FORMATTER));
        oldMember.setRechargeTime(now.format(WebUtils.TIME_FORMATTER));

        memberService.updateById(oldMember);

        return true;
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
                memberService.removeById(member);
                return true;
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @PostMapping("/consume")
    public boolean consume(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                           @RequestParam(value = "currToken", required = false) String currToken,
                           @RequestBody MemberConsumeBody consumeBody) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        if (user == null)
            return false;

        final String account = consumeBody.account;
        final List<ProgramDetail> details = new ArrayList<>();
        BigDecimal consumePrice = new BigDecimal(0);
        for(String programNo : consumeBody.getSelectPrograms()){
            QueryWrapper<ProgramInfo> programQueryWrapper = new QueryWrapper<ProgramInfo>()
                    .eq("program_no", programNo);
            ProgramInfo programInfo = programInfoService.getOne(programQueryWrapper);
            if(programInfo == null)
                return false;
            consumePrice = consumePrice.add(programInfo.getBalance());

            ProgramDetail detail = new ProgramDetail();
            detail.setProgramName(programInfo.getProgramName());
            detail.setBalance(programInfo.getBalance());

            details.add(detail);
        }


        if (Objects.isNull(account) || consumePrice.intValue() == 0)
            return false;

        QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                .eq("account", account);

        Member member = memberService.getOne(queryWrapper);

        // if (member.getBalance().compareTo(decimalConsumePrice) < 0) return false;
        LocalDateTime now = LocalDateTime.now();
        UpdateWrapper<Member> wrapper = new UpdateWrapper<Member>()
                .setSql("balance = balance - " + consumePrice)
                .set("consume_time", now.format(WebUtils.TIME_FORMATTER))
                .eq("account", account);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            final String detailStr = objectMapper.writeValueAsString(details);

            MemberConsumeRecord consumeRecord = new MemberConsumeRecord();
            consumeRecord.setBeforeBalance(member.getBalance());
            consumeRecord.setConsumePrice(consumePrice);
            consumeRecord.setMemberAccount(account);
            consumeRecord.setName(member.getName());
            consumeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
            consumeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
            consumeRecord.setAfterBalance(member.getBalance().subtract(consumePrice));
            consumeRecord.setCardId(member.getCardId());
            consumeRecord.setOperator(user.getUsername());
            consumeRecord.setDetail(detailStr);

            memberConsumeRecordService.save(consumeRecord);

            memberService.update(null, wrapper);
            return true;
        } catch (RuntimeException | JsonProcessingException re) {
            return false;
        }
    }

    @PostMapping("/recharge")
    public boolean recharge(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                            @RequestParam(value = "currToken", required = false) String currToken,
                            @RequestBody MemberRechargeBody consumeBody) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>()
                .eq("account", currUserAccount);
        User user = userService.getOne(userQueryWrapper);

        final String account = consumeBody.account;
        final Integer rechargePrice = consumeBody.rechargePrice;

        if (Objects.isNull(account) || Objects.isNull(rechargePrice))
            return false;

        final BigDecimal decimalRechargePrice = BigDecimal.valueOf(rechargePrice);

        QueryWrapper<Member> queryWrapper = new QueryWrapper<Member>()
                .eq("account", account);

        Member member = memberService.getOne(queryWrapper);

        LocalDateTime now = LocalDateTime.now();
        UpdateWrapper<Member> wrapper = new UpdateWrapper<Member>()
                .setSql("balance = balance + " + rechargePrice)
                .set("recharge_time", now.format(WebUtils.TIME_FORMATTER))
                .eq("account", account);

        try {
            memberService.update(null, wrapper);

            MemberRechargeRecord rechargeRecord = new MemberRechargeRecord();
            rechargeRecord.setBeforeBalance(member.getBalance());
            rechargeRecord.setRechargePrice(decimalRechargePrice);
            rechargeRecord.setMemberAccount(account);
            rechargeRecord.setName(member.getName());
            rechargeRecord.setRecordTime(now.format(WebUtils.TIME_FORMATTER));
            rechargeRecord.setRecordTimeBin(WebUtils.convertTimeStamp(now));
            rechargeRecord.setAfterBalance(member.getBalance().add(decimalRechargePrice));
            rechargeRecord.setCardId(member.getCardId());

            rechargeRecord.setOperator(user.getUsername());

            memberRechargeRecordService.save(rechargeRecord);
            return true;
        } catch (RuntimeException re) {
            return false;
        }
    }

    @Data
    public static class MemberConsumeBody {

        private String account;

        private List<String> selectPrograms;

    }

    @Data
    public static class MemberRechargeBody {

        private String account;

        private Integer rechargePrice;

    }
}
