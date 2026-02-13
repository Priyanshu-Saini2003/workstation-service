package com.in2it.cats.workstation.elastic.module.model;

import lombok.Data;

@Data
public class ElasticSearchFilterDTO {

    private String field;
    private String value;
}
