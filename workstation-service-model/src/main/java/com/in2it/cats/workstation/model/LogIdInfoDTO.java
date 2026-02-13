package com.in2it.cats.workstation.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LogIdInfoDTO {
    @JsonProperty("log_ids")
    private List<String> logIds;
    private String search;
    @JsonProperty("start_date")
    private String startDate;
    @JsonProperty("end_date")
    private String endDate;
    @JsonProperty("header_data")
    private Map<String,Object> headerData;
    @JsonProperty("index_name")
    private List<String>indexName;
}
