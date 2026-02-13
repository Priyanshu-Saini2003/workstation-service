package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

@Data
@Document(collection = "tenant_adapter")
public class TenantAdapterEntity {

    @Id
    private String id;
    private String tenantId;
    @Field(name = "adapter_name")
    private String adapterName;
    @DBRef(lazy = true)
    @Field(name = "domain")
    private DomainEntity domain;
    @DBRef(lazy = true)
    private List<SubDomainEntity> subDomains;
    @DBRef(lazy = true)
    private List<TagEntity> tags;
    private String type;
    @DBRef(lazy = true)
    private List<ProcessingTypeEntity> processingTypes;
    @DBRef(lazy = true)
    private List<ProtocolEntity> protocols;
    private HashMap<String,Object> protocolInfo;
//    private List<ConnectorEntity> protocolModules;
    @DBRef(lazy = true)
    private CategoryEntity category;
   // private List<Object> formFields;
    private boolean status;
    private String icon;
    @CreatedDate
    @Field("created_date")
    private LocalDateTime createdDate;
    @Field("oem")
    private String oem;

}
