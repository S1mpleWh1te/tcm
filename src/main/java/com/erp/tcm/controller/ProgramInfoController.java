package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.ProgramInfo;
import com.erp.tcm.service.ProgramInfoService;
import com.erp.tcm.service.TraceDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/program-info")
public class ProgramInfoController {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999999.99");

    @Autowired
    private ProgramInfoService programInfoService;

    @Autowired
    private TraceDataService traceDataService;

    @GetMapping()
    public List<ProgramInfo> searchProgram(@RequestParam(value = "currUserAccount") String currUserAccount,
                                           @RequestParam(value = "currToken") String currToken,
                                           @RequestParam(value = "programNo", required = false) String programNo) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (StringUtils.hasText(programNo)) {
            QueryWrapper<ProgramInfo> queryWrapper = new QueryWrapper<ProgramInfo>()
                    .eq("program_no", programNo);
            ProgramInfo programInfo = programInfoService.getOne(queryWrapper);
            // 原实现 List.of(null) 会抛 NPE，查询不存在的项目直接 500
            return programInfo == null ? Collections.emptyList() : List.of(programInfo);
        }

        return programInfoService.list();
    }

    @PutMapping()
    public boolean putProgram(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                              @RequestParam(value = "currToken", required = false) String currToken,
                              @RequestBody(required = false) ProgramInfo programInfo) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        if (programInfo == null || !StringUtils.hasText(programInfo.getProgramNo())
                || !StringUtils.hasText(programInfo.getProgramName())
                || !isValidAmount(programInfo.getBalance()))
            return false;

        try {
            final String programNo = programInfo.getProgramNo().trim();
            QueryWrapper<ProgramInfo> queryWrapper = new QueryWrapper<ProgramInfo>()
                    .eq("program_no", programNo);
            ProgramInfo oldProgram = programInfoService.getOne(queryWrapper);
            if (oldProgram != null) {
                // 原实现 updateById(前端对象) 没有 id，实际没有更新却返回 true
                oldProgram.setProgramName(programInfo.getProgramName().trim());
                oldProgram.setBalance(programInfo.getBalance());
                return programInfoService.updateById(oldProgram);
            }

            programInfo.setId(null);
            programInfo.setProgramNo(programNo);
            programInfo.setProgramName(programInfo.getProgramName().trim());
            return programInfoService.save(programInfo);
        } catch (RuntimeException re) {
            return false;
        }
    }

    @DeleteMapping()
    public boolean deleteProgram(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                                 @RequestParam(value = "currToken", required = false) String currToken,
                                 @RequestParam(value = "programNo", required = true) String programNo) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<ProgramInfo> queryWrapper = new QueryWrapper<ProgramInfo>()
                    .eq("program_no", programNo);
            ProgramInfo programInfo = programInfoService.getOne(queryWrapper);
            if (programInfo != null) {
                return programInfoService.removeById(programInfo);
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }

    /**
     * 项目价格不允许为负数、超过字段上限或超过两位小数。
     */
    private static boolean isValidAmount(BigDecimal value) {
        return value != null
                && value.compareTo(BigDecimal.ZERO) >= 0
                && value.abs().compareTo(MAX_AMOUNT) <= 0
                && value.stripTrailingZeros().scale() <= 2;
    }
}
