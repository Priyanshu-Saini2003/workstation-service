package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RunbookDTO {
	@JsonProperty("runbook_id")
	private String runbookId;
	@JsonProperty("runbook_name")
	private String runbookName;
	@JsonProperty("last_run_time")
	private String lastRunTime;
	@JsonProperty("instance_count")
	private Long instanceCount;
}
