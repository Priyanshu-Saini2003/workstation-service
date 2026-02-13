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
@Document(collection = "data_classification")
public class Classification {

    @Id
    private String id;

    @Field("classified_details")
    private List<ConfigurationDetails> details;

    @Field("classified_data")
    private ClassifiedData classifiedData;

    @Data
    public static class ConfigurationDetails {

        @Field("category_name")
        private String categoryName;

        private List<HeaderData> headers;

        @Field("query_data")
        private List<QueryData> queryData;

    }

    @Data
    public static class HeaderData {
        @Field("header_name")
        private String headerName;
        @Field("header_data_type")
        private String headerDataType;
    }

    @Data
    public static class QueryData {
        private String logic;
        private String header;
        private String condition;
        private String[] keywords;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClassifiedData{

        @Field("classified_header")
        @JsonProperty("classified_header")
        private List<Buckets.Header> classifiedHeaders;

        @Field("classified_logs")
        @JsonProperty("classified_logs")
        private List<Map<String,Object>> classifiedLogs;

    }
}
