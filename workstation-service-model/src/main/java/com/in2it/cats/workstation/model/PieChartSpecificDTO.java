package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class PieChartSpecificDTO {

    @JsonProperty("date_warehouse_index_names")
    private List<String> dateWarehouseIndexNames;
    @JsonProperty("start_time")
    private long startTime;
    @JsonProperty("end_time")
    private long endTime;
}