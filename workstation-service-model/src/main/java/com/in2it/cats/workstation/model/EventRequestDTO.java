package com.in2it.cats.workstation.model;

import lombok.Data;

import java.util.Map;
import java.util.Set;

@Data
public class EventRequestDTO {
    private int page;
    private int size;
    private long startTime;
    private long endTime;
    private Set<String> indices;
    private String query;
    private boolean isPause;
    private int interval;
    private Map<String, Set<String>> headers;
}
