package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "MASTER_SUBDOMAIN")
public class SubDomainEntity {

    private String id;
    @Field(name = "name")
    @JsonProperty("name")
    private String subDomainName;
    @Field(name = "domain_id")
    @JsonProperty("domain_id")
    private String domainId;

}
