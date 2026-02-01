package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("change_record")
public class ChangeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 调价人
     */
    @TableField("operator")
    private String operator;

    @TableField("record_time")
    private String recordTime;

    /**
     * 记录时间时间戳
     */
    @TableField("record_time_bin")
    private Long recordTimeBin;
}
