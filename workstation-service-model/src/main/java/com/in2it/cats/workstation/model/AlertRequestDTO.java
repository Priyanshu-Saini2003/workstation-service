package com.in2it.cats.workstation.model;

import lombok.Data;

import java.util.Map;
import java.util.Set;

@Data
public class AlertRequestDTO {
    private long startTime;
    private long endTime;
    private boolean isPause;
    private int page;
    private int size;
    private Map<String, Set<String>> filterInfo;
}
