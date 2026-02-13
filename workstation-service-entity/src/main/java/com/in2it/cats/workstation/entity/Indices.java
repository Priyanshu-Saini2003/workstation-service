package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Indices {
    @Field("index_name")
    private String indexName;

    @Field("alias")
    private String alias;

    @Field("is_custom")
    private boolean isCustom;

    @Field("is_process_data_insert")
    private boolean isProcessDataInsert;
}
