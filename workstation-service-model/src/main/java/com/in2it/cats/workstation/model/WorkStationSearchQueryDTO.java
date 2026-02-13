package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.in2it.cats.workstation.entity.WorkStationSearchQueryEntity;

import lombok.Data;

@Data
public class WorkStationSearchQueryDTO {

    @JsonIgnore
    private List<WorkStationSearchQueryDTO> groups;
    @JsonIgnore
    private List<Filter> filters;
    @JsonIgnore
    private WorkStationSearchQueryEntity.ElasticSearchFilterGroup.LogicalEnum logical;
    private Object query;
    @JsonProperty("query_name")
    private  String queryName;

    @Data
    public static class Filter {
        private String field;
        private String value;
    }
}
