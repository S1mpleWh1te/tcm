package com.erp.tcm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.erp.tcm.entity.TraceData;
import com.erp.tcm.mapper.TraceDataMapper;
import com.erp.tcm.service.TraceDataService;
import org.springframework.stereotype.Service;

@Service
public class TraceDataServiceImpl extends ServiceImpl<TraceDataMapper, TraceData> implements TraceDataService {
}
