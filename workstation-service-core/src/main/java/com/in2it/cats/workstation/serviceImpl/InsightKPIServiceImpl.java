package com.in2it.cats.workstation.serviceImpl;

import com.in2it.cats.workstation.entity.Indices;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.InsightKPIService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.LongBounds;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InsightKPIServiceImpl implements InsightKPIService {

	@Autowired
	private RestHighLevelClient restHighLevelClient;

	private static final Logger logger = LogManager.getLogger(InsightKPIServiceImpl.class);

	@Override
	public ResponseDTO getRealTimeLine(Long startTime, Long endTime, Long interval, List<String> schemaName) {

		try {

			BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
					.filter(QueryBuilders.termsQuery("schemaName", schemaName))
					.filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime).format("epoch_millis"));

			DateHistogramAggregationBuilder dateHistogram = AggregationBuilders.dateHistogram("events_per_bucket")
					.field("timestamp").fixedInterval(new DateHistogramInterval(interval + "ms"))
					.timeZone(ZoneId.of("+00:00")).minDocCount(0).extendedBounds(new LongBounds(startTime, endTime))
					.format("epoch_millis");

			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			sourceBuilder.size(0);
			sourceBuilder.query(boolQuery);
			sourceBuilder.aggregation(dateHistogram);

			SearchRequest searchRequest = new SearchRequest(IndicesEnum.EVENTS.getValue());
			searchRequest.source(sourceBuilder);

			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

			Histogram histogram = searchResponse.getAggregations().get("events_per_bucket");

			List<String> xAxisData = new ArrayList<>();
			List<Long> eventCountData = new ArrayList<>();

			for (Histogram.Bucket bucket : histogram.getBuckets()) {
				xAxisData.add(bucket.getKeyAsString());
				eventCountData.add(bucket.getDocCount());
			}

			Map<String, Object> result = new HashMap<>();

			result.put("columns", List.of("Time", "Event Count"));

			Map<String, Object> xAxis = new HashMap<>();
			xAxis.put("data", xAxisData);
			result.put("xAxis", xAxis);

			Map<String, Object> seriesMap = new HashMap<>();
			seriesMap.put("name", "Event Count");
			seriesMap.put("type", "line");
			seriesMap.put("data", eventCountData);

			result.put("series", List.of(seriesMap));

			return new ResponseDTO(true, result, null);

		} catch (IOException e) {
			throw new RuntimeException(e);
		}

	}

	@Override
	public ResponseDTO getDeviceCountBar(Long startTime, Long endTime, List<String> schemaName) {

		try {

			BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
					.must(QueryBuilders.termsQuery("schemaName", schemaName))
					.must(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime).format("epoch_millis"));

			TermsAggregationBuilder deviceAgg = AggregationBuilders.terms("device_count").field("DeviceName").size(10)
					.order(BucketOrder.count(false));

			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			sourceBuilder.size(0);
			sourceBuilder.query(boolQuery);
			sourceBuilder.aggregation(deviceAgg);

			SearchRequest searchRequest = new SearchRequest(IndicesEnum.EVENTS.getValue());
			searchRequest.source(sourceBuilder);

			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

			Terms terms = searchResponse.getAggregations().get("device_count");

			List<String> deviceNames = new ArrayList<>();
			List<Long> eventCounts = new ArrayList<>();

			for (Terms.Bucket bucket : terms.getBuckets()) {
				deviceNames.add(bucket.getKeyAsString());
				eventCounts.add(bucket.getDocCount());
			}

			Map<String, Object> result = new HashMap<>();

			result.put("columns", List.of("Device Name", "Event Count"));

			Map<String, Object> xAxis = new HashMap<>();
			xAxis.put("data", deviceNames);
			result.put("xAxis", xAxis);

			Map<String, Object> seriesMap = new HashMap<>();
			seriesMap.put("name", "Event Count");
			seriesMap.put("data", eventCounts);

			result.put("series", List.of(seriesMap));

			return new ResponseDTO(true, result, null);

		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public ResponseDTO getTopTenCategories(Long startTime,
	                                       Long endTime,
	                                       List<String> schemaName) {

	    try {

	      
	        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
	                .filter(QueryBuilders.rangeQuery("timestamp")
	                        .gte(startTime)
	                        .lte(endTime)
	                        .format("epoch_millis"))
	                .filter(QueryBuilders.termsQuery("schemaName", schemaName));

	       
	        String scriptSource =
	                "if (doc.containsKey('event_type.keyword') && doc['event_type.keyword'].size()!=0) {" +
	                " return doc['event_type.keyword'].value;" +
	                "} if (doc.containsKey('event_type') && doc['event_type'].size()!=0) {" +
	                " return doc['event_type'].value;" +
	                "} return null;";

	        Script script = new Script(ScriptType.INLINE, "painless", scriptSource, Map.of());

	        TermsAggregationBuilder categoryAgg =
	                AggregationBuilders.terms("event_category_count")
	                        .script(script)
	                        .size(10)
	                        .order(BucketOrder.count(false));

	    
	        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
	        sourceBuilder.size(0);
	        sourceBuilder.query(boolQuery);
	        sourceBuilder.aggregation(categoryAgg);

	        SearchRequest searchRequest = new SearchRequest(IndicesEnum.EVENTS.getValue());
	        searchRequest.source(sourceBuilder);

	        SearchResponse searchResponse =
	                restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

	        Terms terms =
	                (Terms) searchResponse.getAggregations().get("event_category_count");

	        List<String> categories = new ArrayList<>();
	        List<Long> counts = new ArrayList<>();

	        if (terms != null) {
	            for (Terms.Bucket bucket : terms.getBuckets()) {
	                categories.add(bucket.getKeyAsString());
	                counts.add(bucket.getDocCount());
	            }
	        }

	     
	        Map<String, Object> result = new HashMap<>();

	        result.put("columns", List.of("Event Category", "Event Count"));

	        Map<String, Object> xAxis = new HashMap<>();
	        xAxis.put("data", categories);
	        result.put("xAxis", xAxis);

	        Map<String, Object> seriesMap = new HashMap<>();
	        seriesMap.put("name", "Event Count");
	        seriesMap.put("type", "bar");
	        seriesMap.put("data", counts);

	        result.put("series", List.of(seriesMap));

	        return new ResponseDTO(true, result, null);

	    } catch (Exception e) {
	    	throw new RuntimeException(e);
	    }
	}


}
