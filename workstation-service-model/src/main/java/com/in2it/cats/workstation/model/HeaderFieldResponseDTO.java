package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeaderFieldResponseDTO {
	private String fieldName;
    private Long dataCount;
}
