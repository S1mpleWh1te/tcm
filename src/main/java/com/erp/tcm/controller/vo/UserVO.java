package com.erp.tcm.controller.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserVO {

    @JsonProperty("account")
    private String account;

    @JsonProperty("displayName")
    private String displayName;
}
