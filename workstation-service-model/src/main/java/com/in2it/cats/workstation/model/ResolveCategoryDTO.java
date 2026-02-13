package com.in2it.cats.workstation.model;

import lombok.Data;

@Data
public class ResolveCategoryDTO {
    private String alertId;
    private String resolutionCategory;
    private String reason;
}
