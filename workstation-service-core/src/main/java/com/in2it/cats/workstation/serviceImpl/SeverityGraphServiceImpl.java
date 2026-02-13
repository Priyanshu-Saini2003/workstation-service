package com.in2it.cats.workstation.serviceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.SeverityGraphService;

@Service
public class SeverityGraphServiceImpl implements SeverityGraphService{

	    @Autowired
	    RestHighLevelClient restHighLevelClient;
	    
	
	@Override
	public ResponseDTO getAllSeverityCount(List<String> indexIds) {
		
		long total=0;
		List<Map<String, Object>> response=new ArrayList<Map<String, Object>>();
		List<String> lsIndex = indexIds.stream().map(String::toLowerCase).collect(Collectors.toList());
		String [] indexls = lsIndex.toArray(new String[lsIndex.size()]);	
		SearchRequest searchRequest = new SearchRequest();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        searchRequest.indices(indexls);
        sourceBuilder.aggregation(AggregationBuilders
                .terms(Constants.SEVERITY_COUNT)  
                .field(Constants.SEVERITY_KEYWORD)); 
        searchRequest.source(sourceBuilder);
        try {
        	SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        	   Aggregations aggregations = searchResponse.getAggregations();
        	    Terms statusAgg = aggregations.get("severity_count");
        	    for (Terms.Bucket bucket : statusAgg.getBuckets()) {
        	        total+= bucket.getDocCount();
        	    }
        	    

        	    for (Terms.Bucket bucket : statusAgg.getBuckets()) {
        	        String statusValue = bucket.getKeyAsString(); 
        	        long count = bucket.getDocCount(); 
        	        Map<String, Object> high = new HashMap<>();
        	        double percentage = ((double) count / total) * 100;
        	        String formattedPercentage = String.format("%.3f", percentage);
        	        high.put(Constants.VALUE, statusValue);
        	        high.put(Constants.PERCENTAGE, formattedPercentage+"%");
        	        high.put(Constants.TOTAL_COUNT, count);
        	        response.add(high);
        	    }
        	    
        }
        catch (Exception e) {
        	  throw new CatsCustomException(new IllegalArgumentException(Constants.ERROR_FETCHING_LOGS), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.logs");
		}

		return new ResponseDTO(true, response, null);
	}

}
