package com.erp.tcm.controller.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.tcm.entity.TraceData;
import com.erp.tcm.service.TraceDataService;

import java.util.List;

public class CheckTokenUtils {

    public static boolean isAllow(String currUserAccount, String currToken, TraceDataService traceDataService) {
        QueryWrapper<TraceData> queryWrapper = new QueryWrapper<TraceData>()
                .eq("account", currUserAccount)
                .orderByDesc("id");

        final List<TraceData> traceData = traceDataService.list(queryWrapper);
        if (traceData == null || traceData.isEmpty())
            return false;

        TraceData result = traceData.getFirst();

        return result.getToken() != null && result.getToken().equals(currToken);
    }
}
