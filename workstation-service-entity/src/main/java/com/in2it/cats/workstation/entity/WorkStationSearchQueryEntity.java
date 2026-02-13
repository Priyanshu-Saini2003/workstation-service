package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "workstation_search_query")
public class WorkStationSearchQueryEntity {

    private String queryName;

    private ElasticSearchFilterGroup filters;

    @JsonProperty("created_date")
    private String createdDate;
    @JsonProperty("modified_date")

    private String updatedDate;

    private Object query;

    @Data
    public static class ElasticSearchFilterGroup {
        private List<ElasticSearchFilterGroup> groups;

        private List<ElasticSearchFilter> filters;

        private LogicalEnum logical;

        public enum LogicalEnum {
            AND, OR
        }
    }

    @Data
    public static class ElasticSearchFilter {
        private String field;
        private String value;
    }
}
