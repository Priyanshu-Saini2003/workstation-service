package com.in2it.cats.workstation.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "event-classification")
public class EventClassificationEntity {

	@Id
    private String id;

    @JsonProperty("event_classification_name")
    @Field("event_classification_name")
    private String eventClassificationName;
    
    @JsonProperty("event_classification_id")
    @Field("event_classification_id")
    private String eventClassificationId;

    @JsonProperty("schema_name")
    @Field("schema_name")
    private List<SchemaName> schemaName;

    @JsonProperty("origin")
    @Field("origin")
    private String origin;

    @JsonProperty("builder_mode")
    @Field("builder_mode")
    private BuilderMode builderMode;

    @JsonProperty("event_clear_condition")
    @Field("event_clear_condition")
    private EventClearCondition eventClearCondition;

    @JsonProperty("event_classification_tagging")
    @Field("event_classification_tagging")
    private EventClassificationTagging eventClassificationTagging;

    @JsonProperty("framework_mapping")
    @Field("framework_mapping")
    private String frameworkMapping;

    @JsonProperty("techniques")
    @Field("techniques")
    private List<Object> techniques;

    //@CreatedDate
    @JsonProperty("created_on")
    @Field("created_on")
    private LocalDateTime createdOn;
    

    @Field("created_by")
    private String createdBy;

    @LastModifiedDate
    @JsonProperty("updated_on")
    @Field("updated_on")
    private LocalDateTime updatedOn;

    @JsonProperty("status")
    @Field("status")
    private String status;

    @JsonProperty("is_status")
    @Field("is_status")
    private boolean isStatus;

    
    @JsonProperty("trigger")
    @Field("trigger")
    private boolean trigger;
    
    @JsonProperty("is_deleted")
    @Field("is_deleted")
    private boolean isDeleted;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BuilderMode {

        @JsonProperty("selected_builder_mode")
        @Field("selected_builder_mode")
        private String selectedBuilderMode;

        @JsonProperty("event_entity_headers")
        private List<String> eventEntityHeaders;

        @JsonProperty("query")
        @Field("query")
        private String query;

        @JsonProperty("builder_data")
        @Field("builder_data")
        private  Object builderData;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EventClassificationTagging {

        @JsonProperty("category")
        @Field("category")
        private List<String> category;

        @JsonProperty("associated_sub_category")
        @Field("associated_sub_category")
        private List<String> associatedSubCategory;

        @JsonProperty("low_level_category")
        @Field("low_level_category")
        private List<String> lowlevelCategory;

        @JsonProperty("event_type")
        @Field("event_type")
        private List<String> eventType;

        @JsonProperty("group_by")
        @Field("group_by")
        private String groupBy;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EventClearCondition {

        @JsonProperty("selected_builder_mode")
        @Field("selected_builder_mode")
        private String selectedBuilderMode;

        @JsonProperty("event_entity_headers")
        private List<String> eventEntityHeaders;

        @JsonProperty("query")
        @Field("query")
        private String query;

        @JsonProperty("clear_event_wait_time")
        @Field("clear_event_wait_time")

        private long clearEventWaitTime;

        @JsonProperty("clear_event_wait_time_unit")
        @Field("clear_event_wait_time_unit")
        private String clearEventWaitTimeUnit;

        @JsonProperty("is_clear_event_wait")
        @Field("is_clear_event_wait")
        private boolean clearEventWaitApplied;

        @JsonProperty("logic")
        @Field("logic")
        private String logic;

        @JsonProperty("is_logic")
        @Field("is_logic")
        private boolean logicApplied;

        @JsonProperty("occurence")
        @Field("occurence")
        private long occurence;

        @JsonProperty("is_soccurence")
        @Field("is_soccurence")
        private boolean occurenceApplied;

        @JsonProperty("edit_builder_data")
        @Field("edit_builder_data")
        Object editBuilderData;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SchemaName{
    	
    	private boolean flag;
    	
    	private String schema;
    	
    	@Field("index_name")
    	private String indexName;
    	
    }
}
