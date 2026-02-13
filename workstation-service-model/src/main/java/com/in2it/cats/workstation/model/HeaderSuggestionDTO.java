package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class HeaderSuggestionDTO {

    @JsonProperty("index_name")
    private List<String> indexIds;
    @JsonProperty("header_name")
    private String headerName;
    private int page;
    @Schema(defaultValue = "10", description = "The size of the result set")
    private int size=10;
}
