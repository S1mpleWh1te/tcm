package com.erp.tcm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.controller.util.CheckTokenUtils;
import com.erp.tcm.entity.ProgramInfo;
import com.erp.tcm.service.ProgramInfoService;
import com.erp.tcm.service.TraceDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/program-info")
public class ProgramInfoController {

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
            return List.of(programInfoService.getOne(queryWrapper));
        }

        return programInfoService.list();
    }

    @PutMapping()
    public boolean putProgram(@RequestParam(value = "currUserAccount", required = false) String currUserAccount,
                              @RequestParam(value = "currToken", required = false) String currToken,
                              @RequestBody ProgramInfo programInfo) {
        if (!CheckTokenUtils.isAllow(currUserAccount, currToken, traceDataService))
            throw new IllegalStateException("身份信息过期");

        try {
            QueryWrapper<ProgramInfo> queryWrapper = new QueryWrapper<ProgramInfo>()
                    .eq("program_no", programInfo.getProgramNo());
            if (programInfoService.getOne(queryWrapper) != null) {
                programInfoService.updateById(programInfo);
            } else {
                programInfoService.save(programInfo);
            }
            return true;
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
                programInfoService.removeById(programInfo);
                return true;
            } else return false;
        } catch (RuntimeException re) {
            return false;
        }
    }
}
