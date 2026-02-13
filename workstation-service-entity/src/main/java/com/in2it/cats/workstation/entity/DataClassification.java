package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@Document(collection = "data_classification")
public class DataClassification {

    @Id
    private String id;
    @Field("pipeline_id")
    private String pipelineId;
    @Field("connection_id")
    private String connectionId;
    @Field("index_name")
    private String indexName;
    @Field("parse_index_name")
    private String parseIndexName;
    @Field("node_id")
    private String nodeId;
    private List<Details> details;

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
    public static class Details {
        @Field("category_name")
        private String categoryName;
        private List<HeaderData> headers;
        @Field("query_data")
        private List<QueryData> queryData;

    }
}
