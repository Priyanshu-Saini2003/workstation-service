package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RunbookInstanceDTO {		
	private String instance;
	private String status;
	 @JsonProperty("start_time")
	private String startTime;	
	 @JsonProperty("end_time")
	private String endTime;	
	 @JsonProperty("error_message")
	private String errorMessage;
}
