package com.in2it.cats.workstation.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "alert_tags")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertTagEntity {

     private String id;

     private String name;
}
