package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "custom_view")
public class CustomViewEntity {

    @Id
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
