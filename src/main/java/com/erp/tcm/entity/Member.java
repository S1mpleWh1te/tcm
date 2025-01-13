package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员
 */
@Data
@TableName("member")
public class Member {

    /**
     * 会员ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 账号，推测为手机号
     */
    @TableField("account")
    private String account;

    /**
     * 会员名称
     */
    @TableField("name")
    private String name;

    /**
     * 余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 医保卡号
     */
    @TableField("card_id")
    private String cardId;

    /**
     * 修改时间
     */
    @TableField("mtime")
    private String mtime;

    /**
     * 充值时间
     */
    @TableField("recharge_time")
    private String rechargeTime;

    /**
     * 消费时间
     */
    @TableField("consume_time")
    private String consumeTime;
}
