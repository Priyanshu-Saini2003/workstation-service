package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;
import java.util.Map;

@Data
@Document(collection = "pipelines")
public class PipelineEntity {

//    @Id
//    private String id;
//
//    @Field("pipeline_id")
//    private String pipelineId;
//
//    @Field("pipeline_name")
//    private String pipelineName;
//
//
//    @Field("connection_id")
//    private String connectionId;
//
//    @Field("index_name")
//    private String indexName;
//
//
//    @Field("nodes")
//    private List<Map<String, Object>> nodes;
//
//    @Field("links")
//    private List<Map<String, Object>> links;
//
//
//    @DBRef(lazy = false)
//    ConnectionMasterStatus pipelineStatus;
//
//    @CreatedDate
//    @Field("created_date")
//    private String createdDate;
//
//    @LastModifiedDate
//    @Field("updated_date")
//    private String updatedDate;

    @Id
    private String id;

    @Field("pipeline_id")
    private String pipelineId;

    @Field("pipeline_name")
    private String pipelineName;


    @Field("connection_id")
    private String connectionId;

    @Field("index_name")
    private String indexName;

    @Field("nodes")
    private List<Map<String, Object>> nodes;

    @Field("links")
    private List<Map<String, Object>> links;

    @Field("pipeline_status")
    String pipelineStatus;

//    @DBRef(lazy = false)
//    ConnectionMasterStatus pipelineStatus;

    @Field("created_date")
    private long createdDate;

    @Field("updated_date")
    private long updatedDate;

    @Field("group_id")
    private String groupId;

    @Field("reference_id")
    private String referenceId;

//    @Field("is_deleted")
//    private boolean isdeleted;

    private String stage;

    private String standard;

    private String version;

    @Field("version_and_stage")
    private String versionAndStage;

    @Field("current_tag")
    private boolean currentTag;

    @Field("timestamp_pause")
    private long timestampPause;

    @Field("updated_by")
    private String updatedBy;

    @Field("prev_pip_version")
    private String previousPipeLineVersion;

    @Field("is_affected")
    private boolean isAffected;

    @Field("error_message")
    private String errorMessage ="";

    @Field("stream_name")
    private String streamName;

    @Field("stream_description")
    private String streamDescription;

    @Field("stream_definition")
    private String streamDefinition;

    @Field("application_names")
    private List<String> applicationNames;

    @Field("is_deploy")
    private boolean isDeploy;

    @Field("last_pause")
    private long lastPauseTime;

}
