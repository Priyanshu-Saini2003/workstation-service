package com.in2it.cats.workstation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorklogDetailsDTO {
    @JsonProperty("ticket_id")
    private String ticketId;

    private String ref;
    private String title;

    @JsonProperty("org_name")
    private String orgName;

    private String status;
    private String description;
    private String service;
    private String subservice;
    @JsonProperty("CI")
    private String CI;
}
