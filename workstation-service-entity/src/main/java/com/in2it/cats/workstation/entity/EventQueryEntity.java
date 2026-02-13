package com.in2it.cats.workstation.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "event_query")
public class EventQueryEntity {
	
	@Id
	private String id;
	private String name;
	private String query;
	
}
