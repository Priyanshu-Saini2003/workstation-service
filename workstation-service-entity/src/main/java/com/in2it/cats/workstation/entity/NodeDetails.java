package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "node_details")
public class NodeDetails {

    @Id
    private String id;

	@Field(name = "pipeline_id")
    String pipelineId;

	@Field(name = "pipeline_name")
    String pipelineName;

	@Field(name = "connection_id")
    String connectionId;
	
	
	
	
	@Field(name="node_properties")
	Map<String,Object> nodeProperties;//node single object is save not used default and custom. 

   
	@Field(name = "default_node_properties")
	Map<String, Object> defaultNodeProperties;

    @Field(name = "custom_node_properties")
    Map<String, Object> customNodeProperties;
}
