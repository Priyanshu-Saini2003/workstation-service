package com.in2it.cats.workstation.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ElasticDTO {
    private List<ElasticSearchFilterGroupDTO> filters;
    private int page;
    private int size;
    private long startTime;
    private long endTime;
    private List<String> fields;
    private String searchText;
    @JsonProperty("data_lake")
    private Set<String> dataLake;
    @JsonProperty("data_warehouse")
    private Set<String> dataWarehouse;
    @JsonProperty("date_lake_index_names")
    private Set<String> dateLakeIndexNames;
    @JsonProperty("date_warehouse_index_names")
    private Set<String> dateWarehouseIndexNames;
    private boolean pause;
    @JsonProperty("log_ids")
    private Set<String> logIds;
    @JsonProperty("message_fields")
    List<Map<String,Object>> mesageFields;
    private boolean group;
    private Map<String, Set<String>> headers;
}
