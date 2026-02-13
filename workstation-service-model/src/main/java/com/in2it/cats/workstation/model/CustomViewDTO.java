package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomViewDTO {

    private String id;
    private String viewName;
    private FilteredOptions filteredOptions;
    private Duration duration;
    private long startTime;
    private long endTime;
    private String query;
    private List<DataWarehouse> selectedDataWarehouse;
    private List<String> selectedDataWarehouseIndex;

    @Data
    public static class FilteredOptions {
        private Map<String, List<String>> accordianData;
        private long filterStartTime;
        private long filterEndTime;
    }

    @Data
    public static class Duration {
        private long durationStartTime;
        private long durationEndTime;
        private String duration;
    }

    @Data
    public static class DataWarehouse {
        private String id;
        private String name;
        private boolean isSelected;
    }
}


