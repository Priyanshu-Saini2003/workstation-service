package com.in2it.cats.workstation.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "MASTER_DATA_WAREHOUSE")
public class DataWarehouseMaster {
    @Id
    private String id;
    private String type;
    private String icon;
    private String category;
    private String title;
}
