package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertListDTO {
    private String alertName;
    private String alertId;
    private String alertStatus;
    private String schemaName;
    private String severity;
}
