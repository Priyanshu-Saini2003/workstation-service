package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class RunbookCountDTO {
	private String runbookId;
	private Long count;
}
