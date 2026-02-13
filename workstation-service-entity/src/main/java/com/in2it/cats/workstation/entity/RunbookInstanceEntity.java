package com.in2it.cats.workstation.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "runbook_execution_status")
public class RunbookInstanceEntity {
	private String runbookId;

	private String instance;

	private String status;

	private String startTime;

	private String endTime;

	private String errorMessage;
}
