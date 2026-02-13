package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "MASTER_RESOLUTION_CATEGORY")
public class ResolutionCategoryMasterEntity {
    @Id
    private String id;

    private String name;
}
