package com.in2it.cats.workstation.elastic.module.model;

import java.util.List;
import com.in2it.cats.workstation.elastic.module.enums.LogicalEnum;
import lombok.Data;

@Data
public class ElasticSearchFilterGroupDTO {
    private List<ElasticSearchFilterGroupDTO> groups;
    private List<ElasticSearchFilterDTO> filters;
    private LogicalEnum logical;
}
