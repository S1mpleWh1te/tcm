package com.erp.tcm.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.erp.tcm.entity.ChangeRecord;
import com.erp.tcm.mapper.ChangeRecordMapper;
import com.erp.tcm.service.ChangeRecordService;

@Service
public class ChangeRecordServiceImpl extends ServiceImpl<ChangeRecordMapper, ChangeRecord> implements ChangeRecordService {
}
