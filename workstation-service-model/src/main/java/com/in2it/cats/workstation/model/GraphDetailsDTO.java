package com.in2it.cats.workstation.model;

import lombok.Data;

@Data
public class GraphDetailsDTO {
    private long timestamp;
    private long count;
    private String originalTimeFormat;
}
