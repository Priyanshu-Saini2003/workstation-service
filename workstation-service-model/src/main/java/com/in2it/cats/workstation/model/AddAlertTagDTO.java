package com.in2it.cats.workstation.model;

import lombok.Data;

import java.util.List;

@Data
public class AddAlertTagDTO {

    private String alertId;

    private List<String> alertTags;
}
