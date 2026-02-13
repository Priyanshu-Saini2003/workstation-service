package com.in2it.cats.workstation.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class EventHeaderDataDTO {
	    @JsonIgnore
	    private List<String> schemaName;
	    @JsonProperty("header_name")
	    private String headerName;
	    @JsonProperty("search_value")
	    private String searchValue;
	    private String searchAfter;
}
