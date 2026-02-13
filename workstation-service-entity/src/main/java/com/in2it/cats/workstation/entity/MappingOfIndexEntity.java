package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "mapping_of_index")
public class MappingOfIndexEntity {

    @Id
    private String id;

    @Field("connection_id")
    private String connectionId;

    @Field("data_lake_id")
    private String dataLakeId;

    @Field("data_lake_title")
    private String dataLakeTitle;

    @Field("data_lake_type")
    private String dataLakeType;

    @Field("data_lake_encryption")
    private List<String> dataLakeEncryption;

    @Field("data_lake_category")
    private String dataLakeCategory;

    @Field("adapter_id")
    private String adapterId;

    private boolean isDeleted;

    @Field("mapping_index_connection_info")
    private List<MappingIndexWithConnectionInfo> mappingIndexWithConnectionInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MappingIndexWithConnectionInfo {

        @Field("index_name")
        private String indexName;

        @Field("is_sync")
        private Boolean isSyncSource;

        @Field("connection_info")
        private List<ConnectionInfo> connectionInfo;

        @Field("chunkType")
        private String chunkType;

        @Field("friendlyName")
        private String friendlyName;

    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConnectionInfo {

        @Field("topic")
        private String topic;

        @Field("categorization")
        private String categorization;
    }
}