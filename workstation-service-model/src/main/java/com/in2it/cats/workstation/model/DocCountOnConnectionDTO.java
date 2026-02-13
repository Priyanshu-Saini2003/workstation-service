package com.in2it.cats.workstation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocCountOnConnectionDTO {
	private List<String> indices;
}
