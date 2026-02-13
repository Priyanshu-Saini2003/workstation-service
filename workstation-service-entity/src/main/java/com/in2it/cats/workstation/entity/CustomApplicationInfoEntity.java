package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "CUSTOM_REGISTERED_APPLICATION_INFO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomApplicationInfoEntity {
    private String id;
    private String applicationName;
    private String registeredApplicationName;
}
