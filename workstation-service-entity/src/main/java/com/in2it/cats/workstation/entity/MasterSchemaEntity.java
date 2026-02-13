package com.in2it.cats.workstation.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Document(collection = "master_warehouse_schema")
public class MasterSchemaEntity {

    @Id
    private String id;

    @Field("index_name")
    private String indexName;

    @Field("index_prefix")
    private String indexPrefix;

    private int shards;

    private int replicas;

    @Field("max_segments")
    private int maxSegments;

    @Field("refresh_interval")
    private int refreshInterval;

    @Field(name="warehouse_id")
    private String warehouseId;

    @Field("friendly_name")
    private String friendlyName;

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

}
