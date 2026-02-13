package com.in2it.cats.workstation.model;

import lombok.Data;

import java.util.List;

@Data
public class RequestDTO {
    private long startTime;
    private long endTime;
    private List<String> indexes;
}
