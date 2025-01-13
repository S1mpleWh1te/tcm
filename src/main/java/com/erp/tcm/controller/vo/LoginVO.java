package com.erp.tcm.controller.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginVO {

    @JsonProperty
    private String msg;

    @JsonProperty
    private String displayName;

    @JsonProperty
    private String account;

    @JsonProperty
    private String token;
}
