package com.in2it.cats.workstation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertKpiResponseDTO {

    private String title;
    private String total;
    private String trend;
    private String trendType;
    private boolean checked;

}
