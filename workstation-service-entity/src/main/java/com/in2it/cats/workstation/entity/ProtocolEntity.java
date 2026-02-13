package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "MASTER_PROTOCOL")
public class ProtocolEntity {

    @Id
    private String id;
    
    @Field(name = "name")
    @JsonProperty("protocol_name")
    private String protocolName;
    @JsonProperty("processing_type_id")
    private String processingTypeId;
    
 
}
