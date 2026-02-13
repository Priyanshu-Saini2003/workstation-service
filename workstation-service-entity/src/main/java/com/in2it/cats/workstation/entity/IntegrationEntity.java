package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "integration")
@Data
public class IntegrationEntity {

    @Id
    private String id;
    private String name;
    private Integer version;
    private Integer priority;

    private String sid;
    @Field("ticket_id")
    private String ticketId;
    private String ref;
    private String title;
    @Field("org_id")
    private String orgId;
    @Field("org_name")
    private String orgName;
    private String status;
    private String description;
    private String service;
    @Field("service_id")
    private String serviceId;
    private String subservice;
    @Field("subservice_id")
    private String subserviceId;
    private String CI;
    @Field("public_log")
    private List<WorkLogData> publicLog;
    @Field("private_log")
    private List<WorkLogData> privateLog;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static  class WorkLogData{
        private String dateTime;
        private String userName;
        private String worklogEntry;
    }
}

