package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Document(collection = "tenant_source")
public class SourceConnector {


//	@Id
//	String id;
//	String domainId;
//	String subDomainId;
//	String adapterId;
//	String protocolId;
//	List<Map<String, Object>> formFields;
//	String connectionID;
//	String status;
//	String connectionName;
//	@DBRef(lazy = true)
//	ConnectionMasterStatus connectionMasterStatus;
//    @CreatedDate
//    @Field("created_date")
//    private LocalDateTime createdDate;
@Id
String id;
	String domainId;
	String subDomainId;
	String adapterId;
	String protocolId;
	List<Map<String, Object>> formFields;
	String connectionID;
	String status;
	String connectionName;
	String connectionMasterStatus;
	@CreatedDate
	@Field("created_date")
	private LocalDateTime createdDate;
	private String errorMessage = "";
	@CreatedDate
	@Field("updated_date")
	private LocalDateTime updatedDate;
}

