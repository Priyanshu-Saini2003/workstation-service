package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class HeaderInfo {

    @JsonProperty("fieldName")
    private String fieldName;

    @JsonProperty("headerName")
    private String headerName;

    @JsonProperty("active")
    private boolean isActive;

}