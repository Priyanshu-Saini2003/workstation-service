package com.in2it.cats.workstation.elastic.module.model;

import org.elasticsearch.action.search.SearchResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AfterKeySearchResponseDTO {
	
	@JsonProperty("search_response")
	private SearchResponse searchResponse;
	@JsonProperty("search_afterkey")
	private String searchAfterKey;
}
