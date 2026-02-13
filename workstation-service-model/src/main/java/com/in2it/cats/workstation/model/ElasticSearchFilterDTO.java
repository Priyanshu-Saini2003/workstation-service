package com.in2it.cats.workstation.model;

import com.in2it.cats.workstation.enums.LogicalEnum;
import lombok.Data;

@Data
public class ElasticSearchFilterDTO {

    private String field;
    private String value;
    private LogicalEnum logical;
}
