package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("program_info")
public class ProgramInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("program_no")
    private String programNo;

    @TableField("program_name")
    private String programName;

    @TableField("balance")
    private BigDecimal balance;
}
