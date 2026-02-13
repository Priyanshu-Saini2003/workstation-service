package com.in2it.cats.workstation.model;

import lombok.Data;

@Data
public class WorkLogDTO {
    private String id;
    private String ticketId;
    private String access;
    private String worklogEntry;
}
