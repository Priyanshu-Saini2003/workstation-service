package com.in2it.cats.workstation.model;


import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogsGraphRequestDTO {

	private String type;
	private List<String> indexNames;
	private long startDate;
	private long endDate;
}

