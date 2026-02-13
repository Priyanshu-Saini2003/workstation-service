package com.in2it.cats.workstation.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "MASTER_ALERT_STATUS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertStatusMaster {
    @Id
    private String id;
    @Field("name")
    @JsonProperty("name")
    private String alertName;
}
