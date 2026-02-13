package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "MASTER_WIDGET")
public class WidgetEntity {
    @Id
    private String id;
    @Field("module_name")
    private String moduleName;
    @Field("kpi_name")
    private String kpiName;
    private Object kpi;
}
