package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HeaderDTO {

    private String id;

    @JsonProperty("table_name")
    private String tableName;

    @JsonProperty("module_name")
    private String moduleName;

    @JsonProperty("header_list")
    private List<HeaderInfo> headerList;

}
