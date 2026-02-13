package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class LogDashboardRequestDTO {

    @JsonProperty("startTime")
    private long startTime;

    @JsonProperty("endTime")
    private long endTime;

    @JsonProperty("indexes")
    private List<String> dateLakeIndexNames;

}