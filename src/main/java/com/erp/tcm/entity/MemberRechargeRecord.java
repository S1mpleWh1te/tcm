package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员充值记录
 */
@Data
@TableName("member_recharge_record")
public class MemberRechargeRecord {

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
     * 医保账号
     */
    @TableField("card_id")
    private String cardId;

    /**
     * 充值金额
     */
    @TableField("recharge_price")
    private BigDecimal rechargePrice;

    /**
     * 充值前余额
     */
    @TableField("before_balance")
    private BigDecimal beforeBalance;

    /**
     * 充值后余额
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
}
