package com.erp.tcm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.erp.tcm.entity.ProgramInfo;
import com.erp.tcm.mapper.ProgramInfoMapper;
import com.erp.tcm.service.ProgramInfoService;
import org.springframework.stereotype.Service;

@Service
public class ProgramInfoServiceImpl extends ServiceImpl<ProgramInfoMapper, ProgramInfo> implements ProgramInfoService {
}
