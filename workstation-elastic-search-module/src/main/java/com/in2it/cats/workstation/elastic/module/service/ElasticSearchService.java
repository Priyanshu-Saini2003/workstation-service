package com.in2it.cats.workstation.elastic.module.service;

import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import org.elasticsearch.action.search.SearchResponse;

import com.in2it.cats.workstation.elastic.module.model.AfterKeySearchResponseDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;

import java.io.IOException;
import java.util.Map;

public interface ElasticSearchService {

	SearchResponse search(ElasticSearchDTO elasticDTO);
	AfterKeySearchResponseDTO searchWithSearchAfter(ElasticSearchDTO elasticDTO, String searchAfterKey);
	SearchResponse searchAllData(ElasticSearchDTO elasticDTO);
	SearchResponse searchV2(ElasticSearchV2DTO elasticDTO);
	Boolean compareJsonWithString(Map<String,Object> docMap, String queryInString);
}
