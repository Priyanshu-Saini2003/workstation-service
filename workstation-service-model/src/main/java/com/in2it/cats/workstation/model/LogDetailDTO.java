package com.in2it.cats.workstation.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LogDetailDTO {
    @JsonProperty("connection_id")
    @JsonIgnore
    private String connectionId;
    @JsonProperty("connection_name")
    @JsonIgnore
    private String connectionName;
    @JsonProperty("sub_domains")
    @JsonIgnore
    private List<String> subDomains;
    @JsonProperty("protocols")
    @JsonIgnore
    private List<String> protocols;
    @JsonProperty("adapter_name")
    @JsonIgnore
    private String adapterName;
    @JsonProperty("adapter_icon")
    @JsonIgnore
    private String adapterIcon;
    @JsonProperty("expanded_logs")
    private
    Map<String,Object> expandedLogs;
    @JsonProperty("raw_message")
    private String rawMessage;

}
