package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Document(collection = "MASTER_ISERVE_CI_DETAILS_MAPPING")
@Data
public class IserveCiDetailsMappingEntity {
    @Id
    private String id;
    private Map<String,Map<String, Map<String,String>>> ciMappingDetails;
}
