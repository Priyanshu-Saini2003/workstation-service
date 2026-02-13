package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "MASTER_DOMAIN")
@Data
@NoArgsConstructor
@ToString
@JsonIgnoreProperties({"source", "target"})
public class DomainEntity {
	private String id;
	private String name;
	
	public DomainEntity(String name)
	{
		this.name = name;
	}
}
