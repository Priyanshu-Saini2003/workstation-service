package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventLogRequestDTO {
    private long startTime;
    private long endTime;
    private Set<String> indices;
    private String query;
    private boolean isPause;
    private int interval;
    private Map<String, Set<String>> headers;
    private int page;
    private int size;
}
