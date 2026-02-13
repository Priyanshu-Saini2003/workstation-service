package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "MASTER_CATEGORY")
@Data
@NoArgsConstructor
@ToString
public class CategoryEntity {
    @Id
    private String id;
    @Field(name = "name")
    @JsonProperty("name")
    private String categoryName;

//    public CategoryEntity(String name) {
//        this.categoryName = name;
//    }

}
