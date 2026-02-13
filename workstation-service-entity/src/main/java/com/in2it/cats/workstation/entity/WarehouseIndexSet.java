package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Document(collection = "warehouse_index_set")
public class WarehouseIndexSet {

//    private String id;
//
//    private String pipeline_id;
//
//    @Field("index_name")
//    private List<Indices> indicesList;
//
//    private String indexPrefix;
//
//    private int shards;
//
//    private int replicas;
//
//    private int maxSegments;
//
//    private int refresh_interval;
//
//    @Field(name = "warehouse_id")
//    private String warehouseId;
//
//    @Field(name = "node_id")
//    private String nodeId;
//
//    @CreatedDate
//    private LocalDateTime createdAt;
private String id;

    @Field("pipeline_id")
    private String pipelineId;

    private String connection_id;

    @Field("index_name")
    private List<Indices> indicesList;

    private int shards;

    private int replicas;

    private int maxSegments;

    private int refresh_interval;

    @Field(name = "warehouse_id")
    private String warehouseId;

    @Field(name = "node_id")
    private String nodeId;

    @CreatedDate
    private LocalDateTime createdAt;
}
