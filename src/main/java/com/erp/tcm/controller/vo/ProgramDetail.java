package com.erp.tcm.controller.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProgramDetail {

    private String programName;

    private BigDecimal balance;
}
