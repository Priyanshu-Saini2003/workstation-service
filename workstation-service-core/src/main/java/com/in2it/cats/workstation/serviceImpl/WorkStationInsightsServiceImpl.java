package com.in2it.cats.workstation.serviceImpl;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.entity.PipelineEntity;
import com.in2it.cats.workstation.entity.SourceConnector;
import com.in2it.cats.workstation.entity.WarehouseIndexSet;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.DocCountOnConnectionDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;
import com.in2it.cats.workstation.model.LogsGraphRequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.repository.PipelineRepository;
import com.in2it.cats.workstation.repository.SourceConnectorRepo;
import com.in2it.cats.workstation.repository.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.service.WorkStationInsightsService;

@Component
public class WorkStationInsightsServiceImpl implements WorkStationInsightsService {

	private static final Logger LOG = LogManager.getLogger(WorkStationInsightsServiceImpl.class);
	
	@Autowired
	private RestHighLevelClient restHighLevelClient;
	@Autowired
	private PipelineRepository pipelineRepository;
	@Autowired
	private SourceConnectorRepo connectionRepository;
	@Autowired
	private WarehouseIndexSetRepository warehouseRepository;

	@Override
	public ResponseDTO getDataOnConnection(DocCountOnConnectionDTO indicesDTO) throws IOException
	{
		List<Map<String, Object>> response = new ArrayList<>();
		Map<String, Long> responseHelper = new HashMap<>();
		if((indicesDTO.getIndices() != null || !indicesDTO.getIndices().isEmpty()) )
		{
			for (String indexName : indicesDTO.getIndices()) 
			{
				
				CountRequest countRequest = new CountRequest(indexName.toLowerCase());
				CountResponse countResponse = restHighLevelClient.count(countRequest,
						org.elasticsearch.client.RequestOptions.DEFAULT);
				long count = countResponse.getCount();
				/*if(indexName.toLowerCase().startsWith("i"))
				{
					List<PipelineEntity> pipelines = pipelineRepository.findByIndexName(indexName.toLowerCase());
					String connectionId = null;
					if (!pipelines.isEmpty()) {
						connectionId = pipelines.get(0).getConnectionId();
					}
					if (connectionId != null) {
						SourceConnector sourceConnection = connectionRepository.findByConnectionID(connectionId);
						if (responseHelper.containsKey(sourceConnection.getConnectionName())) {
							long totalCount = responseHelper.get(sourceConnection.getConnectionName());
							responseHelper.put(sourceConnection.getConnectionName(), totalCount + count);
						} else {
							responseHelper.put(sourceConnection.getConnectionName(), count);
						}
					}
					LOG.info("DataLake========= {}",count);
				}
				else if(indexName.toLowerCase().startsWith("dw"))
				{
					WarehouseIndexSet warehouseObj = warehouseRepository.getbyAlias(indexName.toLowerCase());
					if(warehouseObj!=null)
					{
						PipelineEntity pipeline = pipelineRepository.findByPipelineId(warehouseObj.getPipeline_id());
						String connectionId = null;
						if (pipeline != null) {
							connectionId = pipeline.getConnectionId();
						}
						if (connectionId != null) {
							SourceConnector sourceConnection = connectionRepository.findByConnectionID(connectionId);
							if (responseHelper.containsKey(sourceConnection.getConnectionName())) {
								long totalCount = responseHelper.get(sourceConnection.getConnectionName());
								responseHelper.put(sourceConnection.getConnectionName(), totalCount + count);
							} else {
								responseHelper.put(sourceConnection.getConnectionName(), count);
							}
						}
					}
					LOG.info("DataWarehouse========= {}",count);
					
				}*/
				List<PipelineEntity> pipelines = pipelineRepository.findByIndexName(indexName.toLowerCase());
				String connectionId = null;
				if (!pipelines.isEmpty()) {
					connectionId = pipelines.get(0).getConnectionId();
					if (connectionId != null) {
						SourceConnector sourceConnection = connectionRepository.findByConnectionID(connectionId);
						if (responseHelper.containsKey(sourceConnection.getConnectionName())) {
							long totalCount = responseHelper.get(sourceConnection.getConnectionName());
							responseHelper.put(sourceConnection.getConnectionName(), totalCount + count);
						} else {
							responseHelper.put(sourceConnection.getConnectionName(), count);
						}
					}
					LOG.info("DataLake========= {}",count);
				}else{
					WarehouseIndexSet warehouseObj = warehouseRepository.getbyAlias(indexName.toLowerCase()).stream().findFirst().orElse(null);
					if(warehouseObj!=null)
					{
						PipelineEntity pipeline = pipelineRepository.findByPipelineId(warehouseObj.getPipelineId());
						if (pipeline != null) {
							connectionId = pipeline.getConnectionId();
						}
						if (connectionId != null) {
							SourceConnector sourceConnection = connectionRepository.findByConnectionID(connectionId);
							if (responseHelper.containsKey(sourceConnection.getConnectionName())) {
								long totalCount = responseHelper.get(sourceConnection.getConnectionName());
								responseHelper.put(sourceConnection.getConnectionName(), totalCount + count);
							} else {
								responseHelper.put(sourceConnection.getConnectionName(), count);
							}
						}
					}
					LOG.info("DataWarehouse========= {}",count);
				}

			}
		}
		Set<Map.Entry<String, Long>> entrySet = responseHelper.entrySet();
		Iterator<Map.Entry<String, Long>> iterator = entrySet.iterator();
		while(iterator.hasNext())
		{
			Map.Entry<String, Long> entryElement = iterator.next();
			String key = entryElement.getKey();
			long value = entryElement.getValue();
		
			Map<String, Object> responseHelper1 = new HashMap<>();
			responseHelper1.put(Constants.CONNECTION_NAME, key);
			responseHelper1.put(Constants.TOTAL_COUNT, value);
			response.add(responseHelper1);
			
		}
		
		
		return new ResponseDTO(true, response, null);
	}
	
	@Override
	public ResponseDTO getCurrentAndHistoricalLogs(LogsGraphRequestDTO request) {
		Map<String, Object> response = new HashMap<>();
	    if (request.getType().equals(Constants.DAY)) {
	        long previousDay = request.getStartDate();
	        Instant instantObj = Instant.ofEpochMilli(previousDay);
	        LocalDateTime previousDateAndTime = instantObj.atZone(ZoneOffset.UTC).toLocalDateTime();
	        LocalDateTime previousDateAndTimeMinus24 = previousDateAndTime.minusHours(24);
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
	        String startTime1 = formatter.format(previousDateAndTimeMinus24);
	        String endTime1 = formatter.format(previousDateAndTime);
	        
	        List<GraphDetailsDTO> previousData = getCurrentAndHistoricalLogsHelper(request.getType(), request.getIndexNames(), startTime1, endTime1);
	        response.put(Constants.PREVIOUS, previousData);

	        LocalDateTime current = LocalDateTime.now();
	        LocalDateTime currentMinus24 = current.minusHours(24);
	        startTime1 = formatter.format(currentMinus24);
	        endTime1 = formatter.format(current);
	        
	        List<GraphDetailsDTO> currentData = getCurrentAndHistoricalLogsHelper(request.getType(), request.getIndexNames(), startTime1, endTime1);
	        response.put(Constants.CURRENT, currentData);
	        return new ResponseDTO(true, response, null);
	    }
	    else {
	        long weekDay1 = request.getStartDate();
	        Instant instantObj1 = Instant.ofEpochMilli(weekDay1);
	        long weekDay2 = request.getEndDate();
	        Instant instantObj2 = Instant.ofEpochMilli(weekDay2);
	        LocalDateTime weekDayAndTime1 = instantObj1.atZone(ZoneOffset.UTC).toLocalDateTime();
	        LocalDateTime weekDayAndTime2 = instantObj2.atZone(ZoneOffset.UTC).toLocalDateTime();
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
	        String startTime1 = formatter.format(weekDayAndTime1);
	        String endTime1 = formatter.format(weekDayAndTime2);

	        List<GraphDetailsDTO> previousData = getCurrentAndHistoricalLogsHelper(request.getType(), request.getIndexNames(), startTime1, endTime1);
	        response.put(Constants.PREVIOUS, previousData);
	        
	        LocalDateTime current = LocalDateTime.now();
	        LocalDateTime currentMinus_1_Week = current.minusWeeks(1);
	        startTime1 = formatter.format(currentMinus_1_Week);
	        endTime1 = formatter.format(current);
	        
	        List<GraphDetailsDTO> currentData = getCurrentAndHistoricalLogsHelper(request.getType(), request.getIndexNames(), startTime1, endTime1);
	        response.put(Constants.CURRENT, currentData);
	        return new ResponseDTO(true, response, null);
	    }
	}

	private List<GraphDetailsDTO> getCurrentAndHistoricalLogsHelper(String type, List<String> indices, String startTime, String endTime)
	{
		List<SearchRequest> requests = new ArrayList<>();
	    SearchRequest searchRequest = new SearchRequest(indices.toArray(new String[0]));
	    SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
	    BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
	    boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime));
	    int interval = 0;
	    try {
	    	DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
            LocalDateTime start = LocalDateTime.parse(startTime, FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, FORMATTER);
            long durationInSeconds = Duration.between(start, end).getSeconds();
            interval = (int) Math.max(1, durationInSeconds / 10);
        } catch (Exception e) {
            LOG.error("Error parsing date: " + e.getMessage());
        }
	    DateHistogramAggregationBuilder aggregation = AggregationBuilders.dateHistogram("by_interval")
	                .field("timestamp")
	                .fixedInterval(DateHistogramInterval.seconds(interval))
	                .minDocCount(0);

	    searchSourceBuilder.query(boolQuery);
	    searchSourceBuilder.aggregation(aggregation);
	    searchRequest.source(searchSourceBuilder);
	    requests.add(searchRequest);

	    List<GraphDetailsDTO> resultList = new ArrayList<>();
	    List<CompletableFuture<List<GraphDetailsDTO>>> futures = new ArrayList<>();

		for (SearchRequest searchRequestobj : requests) {
			CompletableFuture<List<GraphDetailsDTO>> future = CompletableFuture.supplyAsync(() -> {
				try {
					return executeSearch(searchRequestobj);
				} catch (Exception e) {
					throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(),
							"Failed to execute search request for indices: "
									+ String.join(", ", searchRequest.indices()) + ". Error: " + e.getMessage()
									+ ". Please check the Elasticsearch server");
				}
			});
			futures.add(future);
		}

	        for (CompletableFuture<List<GraphDetailsDTO>> future : futures) {
	            try {
	                resultList.addAll(future.get());
	            } catch (InterruptedException | ExecutionException e) {
	                LOG.error("Exception message : "+e.getMessage()+" Exception cause : "+e.getCause());
	            }
	        }
	        return resultList;
		
	}
	
	private List<GraphDetailsDTO> executeSearch(SearchRequest searchRequest) {
	    SearchResponse searchResponse = null;
	    List<GraphDetailsDTO> graphDetailsList = new ArrayList<>();

	    try {
	        searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
	        Aggregations aggregations = searchResponse.getAggregations();
	        
	        if (aggregations != null) {
	            ParsedDateHistogram dateHistogram = aggregations.get("by_interval");
	            
	            if (dateHistogram != null) {
	                List<? extends Histogram.Bucket> buckets = dateHistogram.getBuckets();
	                
	                if (buckets != null) {
	                    for (Histogram.Bucket bucket : buckets) {
	                        GraphDetailsDTO graphDetailsDTO = new GraphDetailsDTO();
	                        String keyAsString = bucket.getKeyAsString();
	                        long millis = ZonedDateTime.parse(keyAsString).toInstant().toEpochMilli();
	                        graphDetailsDTO.setCount(bucket.getDocCount());
	                        graphDetailsDTO.setTimestamp(millis);
	                        graphDetailsDTO.setOriginalTimeFormat(keyAsString);
	                        graphDetailsList.add(graphDetailsDTO);
	                    }
	                } else {
	                	LOG.error("No buckets found in the date histogram aggregation.");
	                }
	            } else {
	            	LOG.error("Date histogram aggregation not found.");
	            }
	        } else {
	        	LOG.error("No aggregations found in the search response.");
	        }

	    } catch (IOException e) {
	    	LOG.error("Error executing search query: {}", e.getMessage());
	    }

	    return graphDetailsList;
	}		

}

