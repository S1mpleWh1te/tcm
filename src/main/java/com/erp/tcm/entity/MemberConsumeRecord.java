package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员消费记录
 */
@Data
@TableName("member_consume_record")
public class MemberConsumeRecord {

    /**
     * 记录编号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会员账号
     */
    @TableField("member_account")
    private String memberAccount;

    @TableField("name")
    private String name;

    /**
     * 医保卡账号
     */
    @TableField("card_id")
    private String cardId;

    /**
     * 消费金额
     */
    @TableField("consume_price")
    private BigDecimal consumePrice;

    /**
     * 消费前余额
     */
    @TableField("before_balance")
    private BigDecimal beforeBalance;

    /**
     * 消费后余额
     */
    @TableField("after_balance")
    private BigDecimal afterBalance;

    /**
     * 记录时间
     */
    @TableField("record_time")
    private String recordTime;

    /**
     * 记录时间时间戳
     */
    @TableField("record_time_bin")
    private Long recordTimeBin;

    @TableField("operator")
    private String operator;

    @TableField("detail")
    private String detail;
}
