package com.in2it.cats.workstation.entity;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "MASTER_CONNECTION_STATUS")
public class ConnectionMasterStatus {
 
	@Id
	String id;
	String icon;
	String name;


}


