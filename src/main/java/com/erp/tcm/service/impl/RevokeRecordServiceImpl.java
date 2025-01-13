package com.erp.tcm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.erp.tcm.entity.RevokeRecord;
import com.erp.tcm.mapper.RevokeRecordMapper;
import com.erp.tcm.service.RevokeRecordService;
import org.springframework.stereotype.Service;

@Service
public class RevokeRecordServiceImpl extends ServiceImpl<RevokeRecordMapper, RevokeRecord> implements RevokeRecordService {
}
