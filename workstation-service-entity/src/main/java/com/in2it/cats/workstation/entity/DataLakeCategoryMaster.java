package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "MASTER_DATA_LAKE")
public class DataLakeCategoryMaster {
    @Id
    private String id;
    @JsonProperty("dataLakeType")
    private String type;
    private String icon;
    private String category;
    private String title;
    private String[] encryption;
}