package com.erp.tcm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("revoke_record")
public class RevokeRecord {

    @TableId(type= IdType.AUTO)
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
     * 撤销前余额
     */
    @TableField("before_balance")
    private BigDecimal beforeBalance;

    /**
     * 撤销后余额
     */
    @TableField("after_balance")
    private BigDecimal afterBalance;

    /**
     * 撤销类型
     */
    @TableField("revoke_type")
    private String revokeType;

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
