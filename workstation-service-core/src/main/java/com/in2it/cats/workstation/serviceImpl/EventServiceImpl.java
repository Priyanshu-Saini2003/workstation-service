package com.in2it.cats.workstation.serviceImpl;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.elastic.module.service.ParserService;
import com.in2it.cats.workstation.entity.CustomViewEntity;
import com.in2it.cats.workstation.entity.EventClassificationEntity;
import com.in2it.cats.workstation.entity.EventQueryEntity;
import com.in2it.cats.workstation.entity.IserveCiDetailsMappingEntity;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.repository.CustomViewRespository;
import com.in2it.cats.workstation.repository.EventClassificationRepository;
import com.in2it.cats.workstation.repository.EventQueryRepository;
import com.in2it.cats.workstation.repository.IserveCiDetailsMappingRepository;
import com.in2it.cats.workstation.service.EventService;
import com.in2it.cats.workstation.service.SystemOverviewService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.*;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite;
import org.elasticsearch.search.aggregations.bucket.composite.TermsValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.Filters;
import org.elasticsearch.search.aggregations.bucket.filter.FiltersAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.FiltersAggregator;
import org.elasticsearch.search.aggregations.bucket.global.ParsedGlobal;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.ParsedCardinality;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    private static final Logger LOG = LogManager.getLogger(EventServiceImpl.class);

    @Autowired
    private EventQueryRepository eventQueryRepository;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private ParserService parserService;

    @Autowired
    private CustomViewRespository customViewRespository;

    @Autowired
    private EventClassificationRepository eventClassificationRepository;

    @Autowired
    private IserveCiDetailsMappingRepository iserveCiDetailsMappingRepository;

    @Autowired
    private SystemOverviewService systemOverviewService;

    @Override
    public ResponseDTO getClassificationOverview(String eventId, String schemaName) {
        GetAliasesRequest aliasRequest = new GetAliasesRequest(schemaName);
        List<Map<String, Object>> responseMap = new ArrayList<>();
        try {
            GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest,
                    RequestOptions.DEFAULT);
            Set<String> indexName = aliasResponse.getAliases().keySet();

            SearchRequest searchRequest = new SearchRequest(indexName.toArray(new String[0]));
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .should(QueryBuilders.termQuery("eventId_CF", eventId))
                    .should(QueryBuilders.termQuery(Constants.EVENT_ID, eventId));
//			sourceBuilder.query(boolQuery);
            sourceBuilder
                    .query(boolQuery)
                    .fetchSource(null, new String[]{"ci_*"});
            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            if (response != null) {
                SearchHit[] hits = response.getHits().getHits();
                for (SearchHit hit : hits) {
                    Map<String, Object> message = hit.getSourceAsMap();
                    responseMap.add(message);
                }

            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    "Failed to execute search request for indices: " + e.getMessage()
                            + ". Please check the database");
        }

        return new ResponseDTO(true, responseMap, null);
    }

    @Override
    public Map<String, Object> getEventData(String room, EventRequestDTO eventRequestDTO) {
        Map<String, Object> response = new HashMap<>();
//        response.put("total_count", 0);
//        response.put("rows", List.of());
        long before = eventRequestDTO.getEndTime() - eventRequestDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
//        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
//        LOG.info("FE passed time for event live data {} {} {}", eventRequestDTO.getStartTime(), eventRequestDTO.getEndTime(), starTime);
//        QueryBuilder builderQuery = null;
//        if (eventRequestDTO.getQuery() != null && !eventRequestDTO.getQuery().isEmpty()) {
//            builderQuery = parserService.queryStringParser(eventRequestDTO.getQuery());
//        }
//        // base query
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
//        // schemaName query
//        TermsQueryBuilder termsQuery = QueryBuilders.termsQuery("schemaName", eventRequestDTO.getIndices());
//        boolQuery.must(termsQuery);
        // headers query
//        if (eventRequestDTO.getHeaders() != null && !eventRequestDTO.getHeaders().isEmpty()) {
//            for (Map.Entry<String, Set<String>> headerEntry : eventRequestDTO.getHeaders().entrySet()) {
//                String headerName = headerEntry.getKey();
//                Set<String> headerValues = headerEntry.getValue();
//                if (headerValues != null && !headerValues.isEmpty()) {
//                    TermsQueryBuilder headerTermsQuery = QueryBuilders.termsQuery(headerName, headerValues);
//                    boolQuery.must(headerTermsQuery);
//                }
//            }
//        }
        // combine with user query if present
//        BoolQueryBuilder combinedQuery;
//        if (builderQuery != null) {
//            combinedQuery = QueryBuilders.boolQuery().must(builderQuery).must(boolQuery);
//        } else {
//            combinedQuery = boolQuery;
//        }
        // execute search
        String indices = getAllIndexNames(eventRequestDTO.getIndices());
        if (!indices.isEmpty()) {
//            SearchRequest searchRequest = new SearchRequest(Constants.SOCKET_EVENT_INDEX);
//            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
//            searchSourceBuilder.size(500);
//            searchSourceBuilder.query(combinedQuery);
//            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
//            searchRequest.source(searchSourceBuilder);
            try {
//                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
//                SearchHits searchHits = searchResponse.getHits();
//                Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
//                if (!extractedResponse.isEmpty()) {
//                    response.put("rows", extractedResponse.get("rows"));
//                    response.put("total_count", searchHits.getTotalHits().value);
                    // get pie chart graph data
                    PieChartSpecificDTO pieChartSpecificDTO = new PieChartSpecificDTO();
                    pieChartSpecificDTO.setDateWarehouseIndexNames(eventRequestDTO.getIndices().stream().toList());
                    pieChartSpecificDTO.setStartTime(instant.toEpochMilli());
                    pieChartSpecificDTO.setEndTime(instant.plusMillis(before).toEpochMilli());
                    ResponseDTO classifiedAndUnClassifiedPercentageResponse = classifiedAndUnClassifiedPercentage(pieChartSpecificDTO);
                    response.put("classificationStatus", classifiedAndUnClassifiedPercentageResponse.getData());
                    // get eventGraphRepresentation graph data
                    ResponseDTO eventGraphRepresentationResponse = eventGraphRepresentation(pieChartSpecificDTO, eventRequestDTO.getInterval());
                    response.put("eventGraphRepresentation", eventGraphRepresentationResponse.getData());
                    // get event to alert funnel
                    ResponseDTO eventToAlertFunnelResponse = eventToAlertFunnel(pieChartSpecificDTO);
                    response.put("eventToAlertFunnel", eventToAlertFunnelResponse.getData());
                    // get source breakdown graph
                    Map<String, Object> sourceBreakDownResponse = sourceBreakdown(pieChartSpecificDTO);
                    response.put("sourceBreakDown", sourceBreakDownResponse);
                    // get event volume trend graph data
                    Map<String, Object> eventVolumeResponse = eventVolumeTrends(pieChartSpecificDTO, eventRequestDTO.getInterval());
                    response.put("eventVolumeTrend", eventVolumeResponse);
//                }
            } catch (Exception e) {
                LOG.error("error in events fetch in core method {}", e);
            }
        }
//       socketComponent.sendMessage(room, "get_event_message",response);
        return response;
    }

    @Override
    public Map<String, Object> getEventLog(EventLogRequestDTO eventRequestDTO){

        Map<String, Object> response = new HashMap<>();
        response.put("total_count", 0);
        response.put("rows", List.of());
        long before = eventRequestDTO.getEndTime() - eventRequestDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
        LOG.info("FE passed time for event live data {} {} {}", eventRequestDTO.getStartTime(), eventRequestDTO.getEndTime(), starTime);
        QueryBuilder builderQuery = null;
        if (eventRequestDTO.getQuery() != null && !eventRequestDTO.getQuery().isEmpty()) {
            builderQuery = parserService.queryStringParser(eventRequestDTO.getQuery());
        }
        // base query
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
        // schemaName query
        TermsQueryBuilder termsQuery = QueryBuilders.termsQuery("schemaName", eventRequestDTO.getIndices());
        boolQuery.must(termsQuery);
        // headers query
        if (eventRequestDTO.getHeaders() != null && !eventRequestDTO.getHeaders().isEmpty()) {
            for (Map.Entry<String, Set<String>> headerEntry : eventRequestDTO.getHeaders().entrySet()) {
                String headerName = headerEntry.getKey();
                Set<String> headerValues = headerEntry.getValue();
                if (headerValues != null && !headerValues.isEmpty()) {
                    TermsQueryBuilder headerTermsQuery = QueryBuilders.termsQuery(headerName, headerValues);
                    boolQuery.must(headerTermsQuery);
                }
            }
        }
        BoolQueryBuilder combinedQuery;
        if (builderQuery != null) {
            combinedQuery = QueryBuilders.boolQuery().must(builderQuery).must(boolQuery);
        } else {
            combinedQuery = boolQuery;
        }
        // execute search
        String indices = getAllIndexNames(eventRequestDTO.getIndices());
        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(Constants.SOCKET_EVENT_INDEX);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            int page = eventRequestDTO.getPage();
            int size = eventRequestDTO.getSize();

            if (page < 0) page = 0;
            if (size <= 0) size = 10;

            int from = page * size;

            searchSourceBuilder .from(from).size(size).query(combinedQuery).sort("timestamp", SortOrder.DESC);
            searchSourceBuilder.query(combinedQuery);
            searchRequest.source(searchSourceBuilder);
            try {
                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                SearchHits searchHits = searchResponse.getHits();
                Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
                if (!extractedResponse.isEmpty()) {
                    response.put("rows", extractedResponse.get("rows"));
                    response.put("total_count", searchHits.getTotalHits().value);

                }
            } catch (Exception e) {
                LOG.error("error in events fetch in core method {}", e);
            }
        }
//       socketComponent.sendMessage(room, "get_event_message",response);
        return response;

    }

    private String getAllIndexNames(Set<String> indexList) {
        StringBuffer indices = new StringBuffer();
        for (String index : indexList) {
            indices.append(index.toLowerCase()).append(",");
        }
        if (indices.length() > 0) {
            indices.deleteCharAt(indices.length() - 1);
        }
        return indices.toString();
    }

    public Map<String, List<Map<String, Object>>> extractDataFromSearchResponse(SearchResponse searchResponse) {
        return extractUserResponse(searchResponse);
    }

    private Map<String, List<Map<String, Object>>> extractUserResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = new HashMap<>();
        SearchHit[] searchHitsArray = searchResponse.getHits().getHits();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
        List<Map<String, Object>> docList = new ArrayList<>();
        for (SearchHit hit : searchHitsArray) {
            Map<String, Object> hitMap = hit.getSourceAsMap();
            HashMap<String, Object> docMap = new HashMap<>();
            docMap.putAll(hitMap);

            String indexName = hitMap.get("schemaName").toString().toUpperCase();
            docMap.put("indexName", indexName);

            String timestamp = hitMap.get("timestamp").toString();
            if (!timestamp.endsWith("Z")) {
                timestamp = timestamp + "Z";
            }
            Instant instant = Instant.parse(timestamp);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));

            docMap.put("timestamp", dateTime.format(formatter));
            docList.add(docMap);
        }
        indexDocumentsResponse.put("rows", docList);
        return indexDocumentsResponse;
    }


    /**
     * These method will return the percentage of classified and unclassified
     *
     * @param requestData
     * @return
     */
    @Override
    public ResponseDTO classifiedAndUnClassifiedPercentage(PieChartSpecificDTO requestData) {
        List<String> schemaNames = requestData.getDateWarehouseIndexNames();
        if (CollectionUtils.isEmpty(schemaNames)) {
            throw new CatsCustomException(new IllegalArgumentException("Schema name is required"), HttpStatus.BAD_REQUEST.toString(), "schema.name.required");
        }
        String eventsIndex = Constants.SOCKET_EVENT_INDEX;
        List<Map<String, Object>> responseData = new ArrayList<>();
        try {
            String startTimeFormatted = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getStartTime());
            String endTimeFormatted = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getEndTime());
            RangeQueryBuilder timeRangeQuery = QueryBuilders.rangeQuery("timestamp").gte(startTimeFormatted).lte(endTimeFormatted);
            TermsQueryBuilder schemaFilter = QueryBuilders.termsQuery("schemaName", schemaNames);
            BoolQueryBuilder classifiedQuery = QueryBuilders.boolQuery().must(timeRangeQuery).must(schemaFilter).must(QueryBuilders.termQuery("isStatus", "Raised"));
            BoolQueryBuilder unclassifiedQuery = QueryBuilders.boolQuery().must(timeRangeQuery).must(schemaFilter).must(QueryBuilders.termQuery("isStatus", "Cleared"));
            FiltersAggregationBuilder filtersAgg = AggregationBuilders.filters("classificationAgg", new FiltersAggregator.KeyedFilter("classified", classifiedQuery), new FiltersAggregator.KeyedFilter("unclassified", unclassifiedQuery));
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().size(0).aggregation(filtersAgg);
            SearchRequest searchRequest = new SearchRequest(eventsIndex).source(sourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Filters filters = searchResponse.getAggregations().get("classificationAgg");
            long classifiedCount = filters.getBucketByKey("classified").getDocCount();
            long unclassifiedCount = filters.getBucketByKey("unclassified").getDocCount();
            long totalDocs = classifiedCount + unclassifiedCount;
//			double classifiedPercentage = totalDocs > 0 ? (classifiedCount * 100.0 / totalDocs) : 0.0;
//			double unclassifiedPercentage = totalDocs > 0 ? (unclassifiedCount * 100.0 / totalDocs) : 0.0;
            double classifiedPercentage = totalDocs > 0
                    ? BigDecimal.valueOf(classifiedCount * 100.0 / totalDocs)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue()
                    : 0.0;

            double unclassifiedPercentage = totalDocs > 0
                    ? BigDecimal.valueOf(unclassifiedCount * 100.0 / totalDocs)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue()
                    : 0.0;

            responseData.add(Map.of("category", "Classified", "value", classifiedPercentage));
            responseData.add(Map.of("category", "Unclassified", "value", unclassifiedPercentage));
//			responseData.add(Map.of("category", "UnclassifiedCount", "value", unclassifiedCount));
//			responseData.add(Map.of("category", "ClassifiedCount", "value", classifiedCount));

            return new ResponseDTO(true, responseData, null);
        } catch (Exception e) {
            LOG.error("error while setting events data {}", e);
        }
        return new ResponseDTO(false, responseData, null);
    }

    @Override
    public ResponseDTO eventGraphRepresentation(PieChartSpecificDTO requestData, Integer interval) {
        List<String> schemaNames = requestData.getDateWarehouseIndexNames();
        if (CollectionUtils.isEmpty(schemaNames)) {
            throw new CatsCustomException(new IllegalArgumentException("Schema name is required"), HttpStatus.BAD_REQUEST.toString(), "schema.name.required");
        }
        List<String> lowerCaseSchemaNames = schemaNames.stream().filter(Objects::nonNull).map(String::toLowerCase).toList();
        String eventsIndex = Constants.SOCKET_EVENT_INDEX;
        Map<String, Object> responseData = new HashMap<>();
        try {
            SearchRequest searchRequest = buildSearchRequest(requestData, eventsIndex, lowerCaseSchemaNames, interval);
            List<EventGraphDTO> resultList = executeSearchRequest(searchRequest);
            responseData.put("graphData", resultList);
            return new ResponseDTO(true, responseData, null);
        } catch (Exception e) {
            LOG.error("error in events details {}", e);
        }
        return new ResponseDTO(false, responseData, null);
    }

    private SearchRequest buildSearchRequest(PieChartSpecificDTO requestData, String indexName, List<String> schemaNames, int interval) {
        SearchRequest searchRequest = new SearchRequest(indexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getStartTime());
        String endTime = requestData.getEndTime() != 0L ? LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getEndTime()) : null;
        if (startTime != null && endTime != null) {
            boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime));
        } else if (startTime != null) {
            boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(startTime));
        }
        boolQuery.filter(QueryBuilders.termsQuery("schemaName", schemaNames));
        int resolvedInterval = resolveInterval(startTime, endTime, interval);
        DateHistogramAggregationBuilder histogram = AggregationBuilders.dateHistogram("by_interval").field("timestamp").fixedInterval(DateHistogramInterval.seconds(resolvedInterval)).minDocCount(1);
        TermsAggregationBuilder severityAgg = AggregationBuilders.terms("by_severity").field("Severity").size(4);
        histogram.subAggregation(severityAgg);
        sourceBuilder.query(boolQuery);
        sourceBuilder.aggregation(histogram);
        searchRequest.source(sourceBuilder);
        return searchRequest;
    }

    private int resolveInterval(String startTime, String endTime, int interval) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            if (endTime == null) {
                Instant nowMinusTwoMin = Instant.now().minusMillis(120000);
                endTime = nowMinusTwoMin.atOffset(ZoneOffset.UTC).format(formatter);
            }
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            long durationInSeconds = Duration.between(start, end).getSeconds();
            return (int) Math.max(1, durationInSeconds / 10);
        } catch (Exception e) {
            return interval > 0 ? interval : 60;
        }
    }

    private List<EventGraphDTO> executeSearchRequest(SearchRequest request) {
        try {
            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            ParsedDateHistogram histogram = response.getAggregations().get("by_interval");
            List<EventGraphDTO> results = new ArrayList<>();
            for (Histogram.Bucket timeBucket : histogram.getBuckets()) {
                EventGraphDTO dto = new EventGraphDTO();
                dto.setTimestamp(ZonedDateTime.parse(timeBucket.getKeyAsString()).toInstant().toEpochMilli());
                ParsedTerms severityAgg = timeBucket.getAggregations().get("by_severity");
                for (Terms.Bucket severityBucket : severityAgg.getBuckets()) {
                    long count = severityBucket.getDocCount();
                    switch (severityBucket.getKeyAsString().toLowerCase()) {
                        case "critical" -> dto.setCritical(count);
                        case "high" -> dto.setHigh(count);
                        case "medium" -> dto.setMedium(count);
                        case "low" -> dto.setLow(count);
                        default -> {
                        }
                    }
                }
                results.add(dto);
            }
            return results;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "db.err.msg");
        }
    }


    @Override
    public ResponseDTO eventToAlertFunnel(PieChartSpecificDTO requestData) {
        List<String> schemaNames = requestData.getDateWarehouseIndexNames();
        if (CollectionUtils.isEmpty(schemaNames)) {
            throw new CatsCustomException(new IllegalArgumentException("Schema name is required"), HttpStatus.BAD_REQUEST.toString(), "schema.name.required");
        }
        String eventsIndex = "alerts";
        List<String> lowerCaseSchemaNames = schemaNames.stream().filter(Objects::nonNull).map(String::toLowerCase).toList();
        String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getStartTime());
        String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getEndTime());
        try {
            BoolQueryBuilder alertedQuery = QueryBuilders.boolQuery().filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime)).filter(QueryBuilders.termsQuery("schemaName", lowerCaseSchemaNames));
            SearchSourceBuilder alertedSource = new SearchSourceBuilder().query(alertedQuery).size(0);
            SearchRequest alertedRequest = new SearchRequest(eventsIndex).source(alertedSource);
            SearchResponse alertedResponse = restHighLevelClient.search(alertedRequest, RequestOptions.DEFAULT);
            long alertedCount = Objects.requireNonNull(alertedResponse.getHits().getTotalHits()).value;
            BoolQueryBuilder ticketedQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
                    .filter(QueryBuilders.termsQuery("schemaName", lowerCaseSchemaNames))
                    .filter(QueryBuilders.existsQuery("ticketId"));
            SearchSourceBuilder ticketedSource = new SearchSourceBuilder().query(ticketedQuery).size(0);
            SearchRequest ticketedRequest = new SearchRequest(eventsIndex).source(ticketedSource);
            SearchResponse ticketedResponse = restHighLevelClient.search(ticketedRequest, RequestOptions.DEFAULT);
            long ticketedCount = Objects.requireNonNull(ticketedResponse.getHits().getTotalHits()).value;
            long totalDocs = alertedCount;


            ResponseDTO totalLogsDetails  =systemOverviewService.getTotalLogsDetails(requestData.getStartTime(),requestData.getEndTime());
            Map<String,Object> totalLogsCount =(Map<String,Object>) totalLogsDetails.getData();
            double logCount =(double)totalLogsCount.get("count");

            ResponseDTO eventLogs= systemOverviewService.getTotalEventsDetails(requestData.getStartTime(),requestData.getEndTime());
            Map<String,Object> totalEventsCount =(Map<String,Object>) eventLogs.getData();
            double eventCount =(double)totalEventsCount.get("count");

            List<Map<String, Object>> responseList = Arrays.asList(
                    createResponseEntry("Total Events", (long)eventCount,logCount>0?BigDecimal.valueOf(100).subtract(calculatePercentage((long)logCount, (long)eventCount)):BigDecimal.valueOf(0)),
                    createResponseEntry("Alerted", alertedCount, alertedCount>0?BigDecimal.valueOf(100).subtract(calculatePercentage((long)eventCount, alertedCount)):BigDecimal.valueOf(0)),
                    createResponseEntry("Ticketed", ticketedCount, ticketedCount>0?BigDecimal.valueOf(100).subtract(calculatePercentage(alertedCount, ticketedCount)):BigDecimal.valueOf(0))
            );
            return new ResponseDTO(true, responseList, null);

        } catch (Exception e) {
            LOG.error("error in events details {}", e);
        }
        List<Map<String, Object>> responseList = new ArrayList<>();
        return new ResponseDTO(false, responseList, null);
    }


    /**
     * Utility method to count documents where the bucket key represents boolean true.
     */
    private long getTrueBucketCount(Terms terms) {
        if (terms == null) return 0L;
        return terms.getBuckets().stream().filter(bucket -> {
                    Object key = bucket.getKey();
                    return Boolean.TRUE.equals(key) || "true".equalsIgnoreCase(String.valueOf(key));
                })
                .mapToLong(Terms.Bucket::getDocCount)
                .sum();
    }

    private Map<String, Object> createResponseEntry(String label, long value, BigDecimal percent) {
        Map<String, Object> entry = new HashMap<>();
        entry.put("label", label);
        entry.put("value", value);
        entry.put("percent", percent);
        return entry;
    }

    private BigDecimal calculatePercentage(long num1, long num2) {
        if (num1 <= 0) return BigDecimal.ZERO;

        return BigDecimal.valueOf(num1 - num2)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(num1), 4, RoundingMode.DOWN);
    }


//    private int calculatePercentage(long count, long total) {
//        return (total > 0) ? (int) Math.round((count * 100.0) / total) : 0;
//    }

    @Override
    public Map<String, Object> sourceBreakdown(PieChartSpecificDTO requestData) {
        List<String> schemaNames = requestData.getDateWarehouseIndexNames();
        if (CollectionUtils.isEmpty(schemaNames)) {
            throw new CatsCustomException(new IllegalArgumentException("Schema name is required"), HttpStatus.BAD_REQUEST.toString(), "schema.name.required");
        }
        String eventsIndex = Constants.SOCKET_EVENT_INDEX;
        List<String> lowerCaseSchemaNames = schemaNames.stream().filter(Objects::nonNull).map(String::toLowerCase).toList();
        String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getStartTime());
        String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getEndTime());
        try {
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
                    .filter(QueryBuilders.termsQuery("schemaName", lowerCaseSchemaNames));
            TermsAggregationBuilder aggregation = AggregationBuilders.terms("by_connectionName").field("connectionName").size(1000);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().query(boolQuery).size(0).aggregation(aggregation);
            SearchRequest searchRequest = new SearchRequest(eventsIndex).source(sourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Terms byConnectionName = searchResponse.getAggregations().get("by_connectionName");
            long totalDocs = byConnectionName.getBuckets().stream().mapToLong(Terms.Bucket::getDocCount).sum();
            List<Map<String, Object>> result = new ArrayList<>();
            for (Terms.Bucket bucket : byConnectionName.getBuckets()) {
                String category = bucket.getKeyAsString();
                long count = bucket.getDocCount();
                double percentage = (totalDocs > 0) ? (count * 100.0 / totalDocs) : 0;
                Map<String, Object> entry = new HashMap<>();
                entry.put("category", category);
                entry.put("value", count);
                entry.put("percentage", Math.round(percentage * 100.0) / 100.0);
                result.add(entry);
            }
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("data", result);
            return responseMap;

        } catch (Exception e) {
            LOG.error("error in events fetch {}", e);
        }
        Map<String, Object> responseMap = new HashMap<>();
        List<Map<String, Object>> result = new ArrayList<>();
        responseMap.put("data", result);
        return responseMap;
    }


    @Override
    public Map<String, Object> eventVolumeTrends(PieChartSpecificDTO requestData, Integer interval) {
        List<String> schemaNames = requestData.getDateWarehouseIndexNames();
        if (CollectionUtils.isEmpty(schemaNames)) {
            throw new CatsCustomException(new IllegalArgumentException("Schema name is required"), HttpStatus.BAD_REQUEST.toString(), "schema.name.required");
        }
        String indexName = Constants.SOCKET_EVENT_INDEX;
        String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getStartTime());
        String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(requestData.getEndTime());
        RangeQueryBuilder timeRangeQuery = QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime);
        TermsQueryBuilder schemaQuery = QueryBuilders.termsQuery("schemaName", schemaNames);
        BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery().must(timeRangeQuery).must(schemaQuery);
        int resolvedInterval = resolveInterval(startTime, endTime, interval);
        DateHistogramAggregationBuilder dateHistogram = AggregationBuilders.dateHistogram("events_over_time").field("timestamp").fixedInterval(DateHistogramInterval.seconds(resolvedInterval)).minDocCount(1);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().query(combinedQuery).aggregation(dateHistogram).size(0);
        SearchRequest searchRequest = new SearchRequest(indexName).source(sourceBuilder);
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Histogram histogram = searchResponse.getAggregations().get("events_over_time");
            List<Map<String, Object>> trends = new ArrayList<>();
            for (Histogram.Bucket bucket : histogram.getBuckets()) {
                Map<String, Object> entry = new HashMap<>();
                ZonedDateTime zonedDateTime = (ZonedDateTime) bucket.getKey();
                long millis = zonedDateTime.toInstant().toEpochMilli();
                entry.put("timestamp", millis);
                entry.put("value", bucket.getDocCount());
                trends.add(entry);
            }
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("data", trends);
            return responseMap;
        } catch (Exception e) {
            LOG.error("error in events fetch {}", e);
        }
        Map<String, Object> responseMap = new HashMap<>();
        List<Map<String, Object>> trends = new ArrayList<>();
        responseMap.put("data", trends);
        return responseMap;
    }


    @Override
    public ResponseDTO saveQuery(QueryDTO dto) {
        EventQueryEntity queryEntity = new EventQueryEntity();
        queryEntity.setName(dto.getName());
        queryEntity.setQuery(dto.getQuery());
        eventQueryRepository.save(queryEntity);
        return new ResponseDTO(true, "Query has been saved successfully.", null);
    }

    @Override
    public ResponseDTO isUniqueQueryName(String queryName) {
        if (queryName == null || queryName.isEmpty())
            throw new CatsCustomException(new IllegalArgumentException("Query name can not be null, empty or blank"), HttpStatus.BAD_REQUEST.toString(), "missing.request.param.msg");
        boolean existsByName = eventQueryRepository.existsByName(queryName);
        return new ResponseDTO(true, !existsByName, null);
    }

    @Override
    public ResponseDTO getAllQuery() {
        List<EventQueryEntity> queries = eventQueryRepository.findAll();
        List<QueryDTO> response = queries.stream().map(query -> mapper.map(query, QueryDTO.class)).toList();
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO getSimilarEvents(String eventId, int page, int size) {
        Map<String, Object> responseBody = new HashMap<>();
        SearchRequest grpIdRequest = new SearchRequest(IndicesEnum.EVENTS.getValue())
                .source(new SearchSourceBuilder()
                        .query(QueryBuilders.termQuery(Constants.EVENT_ID, eventId))
                        .size(1)
                        .fetchSource(new String[]{"groupId"}, null));

        try {
            SearchResponse grpIdResponse = restHighLevelClient.search(grpIdRequest, RequestOptions.DEFAULT);
            String groupId = (String) grpIdResponse.getHits().getHits()[0].getSourceAsMap().get("groupId");
            SearchRequest request = new SearchRequest(IndicesEnum.EVENTS.getValue())
                    .source(new SearchSourceBuilder()
                            .query(QueryBuilders.termQuery("groupId", groupId))
                            .from(page * size)
                            .size(size));

            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            responseBody.put(Constants.SIMILAR_EVENTS, getResultsFromResponse(response));
            responseBody.put(Constants.TOTAL_COUNT, response.getHits().getTotalHits().value);

        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
        }

        return new ResponseDTO(true, responseBody, null);
    }

    private List<Map<String, Object>> getResultsFromResponse(SearchResponse response) {
        return Arrays.stream(response.getHits().getHits())
                .map(SearchHit::getSourceAsMap)
                .collect(Collectors.toList());
    }


    @Override
    public ResponseDTO saveAndUpdateCustomView(CustomViewDTO customView) {
        CustomViewEntity entity;
        if (customView.getId() != null) {
            entity = customViewRespository.findById(customView.getId())
                    .map(existingEntity -> {
                        mapDtoToEntity(customView, existingEntity);
                        return existingEntity;
                    })
                    .orElseGet(() -> {
                        CustomViewEntity newEntity = new CustomViewEntity();
                        mapDtoToEntity(customView, newEntity);
                        return newEntity;
                    });
        } else {
            entity = new CustomViewEntity();
            mapDtoToEntity(customView, entity);
        }
        CustomViewEntity savedEntity = customViewRespository.save(entity);
        CustomViewDTO responseDto = mapEntityToDto(savedEntity);
        return new ResponseDTO(true, responseDto, null);
    }


    private void mapDtoToEntity(CustomViewDTO dto, CustomViewEntity entity) {
        entity.setId(dto.getId());
        entity.setViewName(dto.getViewName());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setQuery(dto.getQuery());
        entity.setSelectedDataWarehouseIndex(dto.getSelectedDataWarehouseIndex());

        // Map FilteredOptions
        if (dto.getFilteredOptions() != null) {
            CustomViewEntity.FilteredOptions fo = new CustomViewEntity.FilteredOptions();
            fo.setAccordianData(dto.getFilteredOptions().getAccordianData());
            fo.setFilterStartTime(dto.getFilteredOptions().getFilterStartTime());
            fo.setFilterEndTime(dto.getFilteredOptions().getFilterEndTime());
            entity.setFilteredOptions(fo);
        } else {
            entity.setFilteredOptions(null);
        }

        if (dto.getDuration() != null) {
            CustomViewEntity.Duration dur = new CustomViewEntity.Duration();
            dur.setDurationStartTime(dto.getDuration().getDurationStartTime());
            dur.setDurationEndTime(dto.getDuration().getDurationEndTime());
            dur.setDuration(dto.getDuration().getDuration());
            entity.setDuration(dur);
        } else {
            entity.setDuration(null);
        }

        if (dto.getSelectedDataWarehouse() != null) {
            List<CustomViewEntity.DataWarehouse> warehouses = dto.getSelectedDataWarehouse().stream()
                    .map(dwDto -> {
                        CustomViewEntity.DataWarehouse dw = new CustomViewEntity.DataWarehouse();
                        dw.setId(dwDto.getId());
                        dw.setName(dwDto.getName());
                        dw.setSelected(dwDto.isSelected());
                        return dw;
                    })
                    .toList();
            entity.setSelectedDataWarehouse(warehouses);
        } else {
            entity.setSelectedDataWarehouse(null);
        }
    }

    private CustomViewDTO mapEntityToDto(CustomViewEntity entity) {
        CustomViewDTO dto = new CustomViewDTO();
        dto.setId(entity.getId());
        dto.setViewName(entity.getViewName());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setQuery(entity.getQuery());
        dto.setSelectedDataWarehouseIndex(entity.getSelectedDataWarehouseIndex());

        // Map FilteredOptions
        if (entity.getFilteredOptions() != null) {
            CustomViewDTO.FilteredOptions fo = new CustomViewDTO.FilteredOptions();
            fo.setAccordianData(entity.getFilteredOptions().getAccordianData());
            fo.setFilterStartTime(entity.getFilteredOptions().getFilterStartTime());
            fo.setFilterEndTime(entity.getFilteredOptions().getFilterEndTime());
            dto.setFilteredOptions(fo);
        }

        // Map Duration
        if (entity.getDuration() != null) {
            CustomViewDTO.Duration dur = new CustomViewDTO.Duration();
            dur.setDurationStartTime(entity.getDuration().getDurationStartTime());
            dur.setDurationEndTime(entity.getDuration().getDurationEndTime());
            dur.setDuration(entity.getDuration().getDuration());
            dto.setDuration(dur);
        }

        // Map SelectedDataWarehouse
        if (entity.getSelectedDataWarehouse() != null) {
            List<CustomViewDTO.DataWarehouse> warehouses = entity.getSelectedDataWarehouse().stream()
                    .map(dwEntity -> {
                        CustomViewDTO.DataWarehouse dw = new CustomViewDTO.DataWarehouse();
                        dw.setId(dwEntity.getId());
                        dw.setName(dwEntity.getName());
                        dw.setSelected(dwEntity.isSelected());
                        return dw;
                    })
                    .toList();
            dto.setSelectedDataWarehouse(warehouses);
        }
        return dto;
    }

    @Override
    public ResponseDTO getEventHeaderWithCount() {

        GroupedHeaderFieldResponseDTO grouped = new GroupedHeaderFieldResponseDTO();
        try {
//            String[] schemaArray = headerFilterDTO.getSchemaName().toArray(new String[0]);
            GetAliasesRequest aliasRequest = new GetAliasesRequest(Constants.SOCKET_EVENT_INDEX);
            GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
            Set<String> indices = aliasResponse.getAliases().keySet();

            if (indices.isEmpty()) {
                return new ResponseDTO(true, new GroupedHeaderFieldResponseDTO(), null);
            }

            GetMappingsRequest mappingsRequest = new GetMappingsRequest().indices(indices.toArray(new String[0]));
            GetMappingsResponse getMappingsResponse = restHighLevelClient.indices().getMapping(mappingsRequest, RequestOptions.DEFAULT);

            MappingMetadata mappingMetadata = getMappingsResponse.mappings().values().iterator().next();
            Map<String, Object> properties = (Map<String, Object>) mappingMetadata.getSourceAsMap().get("properties");

            if (properties == null || properties.isEmpty()) {
                return new ResponseDTO(true, Collections.emptyList(), null);
            }

            Set<String> fieldPaths = new HashSet<>();
            extractFields("", properties, fieldPaths);

            List<String> allFields = new ArrayList<>(fieldPaths);
            int batchSize = 30;


            if (fieldPaths.isEmpty()) {
                return new ResponseDTO(true, new GroupedHeaderFieldResponseDTO(), null);
            }

            for (int i = 0; i < allFields.size(); i += batchSize) {
                List<String> batch = allFields.subList(i, Math.min(i + batchSize, allFields.size()));

                AggregationBuilder aggregationBuilder = AggregationBuilders.global("all_docs");
                for (String field : batch) {
                    aggregationBuilder.subAggregation(
                            AggregationBuilders.cardinality(field + "_cardinality")
                                    .field(field)
                                    .precisionThreshold(100)
                    );
                }

                SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                        .size(0)
                        .timeout(TimeValue.timeValueSeconds(15))
                        .aggregation(aggregationBuilder);

                SearchRequest searchRequest = new SearchRequest(indices.toArray(new String[0]));
                searchRequest.source(searchSourceBuilder);


                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);


                ParsedGlobal parsedGlobal = searchResponse.getAggregations().get("all_docs");

                for (String field : batch) {
                    ParsedCardinality cardinalityAgg = parsedGlobal.getAggregations().get(field + "_cardinality");
                    long count = cardinalityAgg.getValue();

                    HeaderFieldResponseDTO dto = new HeaderFieldResponseDTO(field, count);
                    switch (determineCategory(field)) {
                        case "Device Information" -> grouped.getDeviceInformation().add(dto);
                        case "Classification" -> grouped.getClassification().add(dto);
                        case "Event Metadata" -> grouped.getEventMetadata().add(dto);
                    }
                }


            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
        }
        return new ResponseDTO(true, grouped, null);
    }

    private void extractFields(String prefix, Map<String, Object> properties, Set<String> fieldPaths) {
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            String fieldName = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Map<String, Object> fieldProps = (Map<String, Object>) entry.getValue();

            String fieldType = (String) fieldProps.get("type");
            if ("object".equals(fieldType) || "nested".equals(fieldType)) {
                Map<String, Object> subProperties = (Map<String, Object>) fieldProps.get("properties");
                if (subProperties != null) {
                    extractFields(fieldName, subProperties, fieldPaths);
                }
            } else {
                fieldPaths.add(fieldName);
            }
        }
    }


    private String determineCategory(String fieldName) {
        String lower = fieldName.toLowerCase();

        if (lower.contains("device") || lower.contains("oem")) {
            return "Device Information";
        }

        if (lower.contains("domain") || lower.contains("subdomain") ||
                lower.contains("cve") || lower.contains("framework")) {
            return "Classification";
        }

        return "Event Metadata";
    }

    @Override
    public ResponseDTO getEventHeaderWithData(EventHeaderDataDTO eventHeaderDataDTO) {
        List<String> schemas = eventHeaderDataDTO.getSchemaName();
        String headerName = eventHeaderDataDTO.getHeaderName();
        String searchValue = eventHeaderDataDTO.getSearchValue();
        String searchAfter = eventHeaderDataDTO.getSearchAfter() != null ? eventHeaderDataDTO.getSearchAfter() : null;

        if (headerName == null || headerName.isBlank()) {
            throw new CatsCustomException(
                    new IllegalArgumentException("Header name is required"),
                    HttpStatus.BAD_REQUEST.toString(),
                    "header.name.required"
            );
        }

        List<String> indexPatterns = schemas.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        SearchRequest searchRequest = new SearchRequest(indexPatterns.toArray(new String[0]));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .size(0)
                .timeout(TimeValue.timeValueSeconds(15));

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.existsQuery(headerName));
        searchSourceBuilder.query(boolQuery);

        TermsValuesSourceBuilder sourceBuilder = new TermsValuesSourceBuilder("header_field")
                .field(headerName)
                .missingBucket(false);

        if (searchValue != null && !searchValue.isBlank()) {
            String wildcardPattern = "*" + searchValue.trim() + "*";
            boolQuery.must(QueryBuilders.wildcardQuery(headerName, wildcardPattern));
        }

        CompositeAggregationBuilder compositeAgg = AggregationBuilders
                .composite("distinct_values", List.of(sourceBuilder))
                .size(10);

        if (searchAfter != null && !searchAfter.isBlank()) {
            Map<String, Object> afterKey = Map.of("header_field", searchAfter);
            compositeAgg.aggregateAfter(afterKey);
        }

        searchSourceBuilder.aggregation(compositeAgg);
        searchRequest.source(searchSourceBuilder);

        try {
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            List<String> values = new ArrayList<>();
            String nextAfterKey = null;

            Aggregations aggregations = response.getAggregations();
            if (aggregations != null) {
                ParsedComposite composite = aggregations.get("distinct_values");
                if (composite != null) {
                    for (CompositeAggregation.Bucket bucket : composite.getBuckets()) {
                        Object rawValue = bucket.getKey().get("header_field");
                        if (rawValue != null) {
                            values.add(rawValue.toString());
                        }
                    }

                    Map<String, Object> afterKeyMap = composite.afterKey();
                    if (afterKeyMap != null) {
                        Object keyVal = afterKeyMap.get("header_field");
                        if (keyVal != null) {
                            nextAfterKey = keyVal.toString();
                        }
                    }
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put(Constants.HEADERS_VALUES, values);
            result.put("next_search_after", nextAfterKey);

            return new ResponseDTO(true, result, null);

        } catch (IOException e) {
            throw new CatsCustomException(
                    e,
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    "aggregate.response.index"
            );
        }
    }


    @Override
    public ResponseDTO getCustomView(String id) {
        Optional<CustomViewEntity> entityOpt = customViewRespository.findById(id);
        if (entityOpt.isPresent()) {
            ModelMapper modelMapper = new ModelMapper();
            CustomViewDTO dto = modelMapper.map(entityOpt.get(), CustomViewDTO.class);
            return new ResponseDTO(true, dto, null);
        } else {
            return new ResponseDTO(true, new ArrayList<>(), null);
        }
    }

    @Override
    public ResponseDTO getCustomViewDropDown() {
        List<CustomViewEntity> customViewEntities = customViewRespository.findAll();
        if (customViewEntities.isEmpty()) {
            return new ResponseDTO(true, List.of(), null);
        }
        List<Map<String, String>> viewList = customViewEntities.stream().map(entity -> Map.of("id", entity.getId(), "viewName", entity.getViewName())).toList();
        return new ResponseDTO(true, viewList, null);
    }


    @Override
    public ResponseDTO validateViewName(String viewName) {
        boolean exists = customViewRespository.existsByViewName(viewName);
        return new ResponseDTO(true, exists, null);
    }

//    @Override
//    public ResponseDTO getIServeCiDetails(String eventId, String schemaName) {
//        return new ResponseDTO(true, getIServeCiDetail(eventId, schemaName), null);
//    }


//	private List<Map<String, Object>> getIServeCiDetail(String eventId, String schemaName) {
//		if (eventId == null || eventId.isBlank()) {
//			return Collections.emptyList();
//		}
//
//		try {
//
//			GetAliasesResponse aliasResponse = restHighLevelClient.indices()
//					.getAlias(new GetAliasesRequest(schemaName), RequestOptions.DEFAULT);
//			Set<String> indexNamesSet = aliasResponse.getAliases().keySet();
//			if (indexNamesSet.isEmpty()) {
//				return Collections.emptyList();
//			}
//			String[] indices = indexNamesSet.toArray(new String[0]);
//			SearchRequest searchRequest = new SearchRequest(indices);
//			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
//					.query(QueryBuilders.termQuery(Constants.EVENT_ID, eventId))
//					.size(1)
//					.fetchSource(new String[]{"ci_*"}, null)
//					.trackTotalHits(false);
//
//			searchRequest.source(sourceBuilder);
//			SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
//
//			SearchHit[] hits = response.getHits().getHits();
//			if (hits.length == 0) {
//				return Collections.emptyList();
//			}
//			Map<String, Object> source = hits[0].getSourceAsMap();
//
//			if (source == null || source.isEmpty()) {
//				return Collections.emptyList();
//			}
//			return Collections.singletonList(source);
//
//		} catch (Exception e) {
//			throw new CatsCustomException(
//					e,
//					HttpStatus.INTERNAL_SERVER_ERROR.toString(),
//					"Failed to execute search request: " + e.getMessage()
//			);
//		}
//	}
    public ResponseDTO getEventGroupDetails(String eventId) {


        Map<String, Object> responseBody = new HashMap<>();
        SearchRequest grpIdRequest = new SearchRequest(IndicesEnum.EVENTS.getValue())
                .source(new SearchSourceBuilder()
                        .query(QueryBuilders.termQuery(Constants.EVENT_ID, eventId))
                        .size(1));

        try {
            SearchResponse searchResponse = restHighLevelClient.search(grpIdRequest, RequestOptions.DEFAULT);
            Map<String, Object> sourceAsMap = searchResponse.getHits().getHits()[0].getSourceAsMap();
            String eventClassificationID = (String) searchResponse.getHits().getHits()[0].getSourceAsMap().get("eventClassificationID");
            EventClassificationEntity eventClassificationEntity = eventClassificationRepository.findByEventClassificationId(eventClassificationID).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("event classification not found for given event id"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
            List<String> eventEntityHeaders = eventClassificationEntity.getBuilderMode().getEventEntityHeaders();

            Map<String, Object> result = new HashMap<>();
            try {
                result = eventEntityHeaders.stream()
                        .collect(Collectors.toMap(
                                header -> header,
                                header -> sourceAsMap.get(header)
                        ));
            } catch (Exception e) {
                return new ResponseDTO(true, Map.of(), null);
            }


            return new ResponseDTO(true, result, null);


        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
        }

    }

    @Override
    public ResponseDTO getIServeCiDetails(String eventId, String schemaName) {

        Map<String, Object> responseMap = new HashMap<>();

        if (schemaName == null || schemaName.trim().isEmpty()) {
            responseMap.put("source", null);
            responseMap.put("lookup", Collections.emptyMap());
            responseMap.put("ciDetails", Collections.emptyList());
            return new ResponseDTO(false, responseMap, null);
        }

        Optional<IserveCiDetailsMappingEntity> optionalEntity =
                iserveCiDetailsMappingRepository.findFirstBy();

        if (optionalEntity.isEmpty()) {
            responseMap.put("source", null);
            responseMap.put("lookup", Collections.emptyMap());
            responseMap.put("ciDetails", Collections.emptyList());
            return new ResponseDTO(false, responseMap, null);
        }

        IserveCiDetailsMappingEntity entity = optionalEntity.get();
        Map<String, Map<String, Map<String, String>>> ciMappingDetails =
                entity.getCiMappingDetails();

        Map<String, Map<String, String>> schemaDetails =
                ciMappingDetails != null ? ciMappingDetails.get(schemaName) : null;

        if (schemaDetails == null || schemaDetails.isEmpty()) {
            responseMap.put("source", null);
            responseMap.put("lookup", Collections.emptyMap());
            responseMap.put("ciDetails", Collections.emptyList());
            return new ResponseDTO(true, responseMap, null);
        }

        Map.Entry<String, Map<String, String>> entry =
                schemaDetails.entrySet().iterator().next();

        String source = entry.getKey();
        Map<String, String> lookup = entry.getValue();

        List<Map<String, Object>> ciDetail =
                getIServeCiDetail(eventId, schemaName);

        responseMap.put("source", source);
        responseMap.put("lookup", lookup != null ? lookup : Collections.emptyMap());
        responseMap.put("ciDetails", ciDetail != null ? ciDetail : Collections.emptyList());

        return new ResponseDTO(true, responseMap, null);
    }


    private List<Map<String, Object>> getIServeCiDetail(String eventId, String schemaName) {
        if (eventId == null || eventId.isBlank()) {
            return Collections.emptyList();
        }

        try {

            GetAliasesResponse aliasResponse = restHighLevelClient.indices()
                    .getAlias(new GetAliasesRequest(schemaName), RequestOptions.DEFAULT);
            Set<String> indexNamesSet = aliasResponse.getAliases().keySet();
            if (indexNamesSet.isEmpty()) {
                return Collections.emptyList();
            }
            String[] indices = indexNamesSet.toArray(new String[0]);
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                    .query(QueryBuilders.termQuery(Constants.EVENT_ID, eventId))
                    .size(1)
                    .fetchSource(new String[]{"ci_*"}, null)
                    .trackTotalHits(false);

            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            SearchHit[] hits = response.getHits().getHits();
            if (hits.length == 0) {
                return Collections.emptyList();
            }
            Map<String, Object> source = hits[0].getSourceAsMap();

            if (source == null || source.isEmpty()) {
                return Collections.emptyList();
            }
            return Collections.singletonList(source);

        } catch (Exception e) {
            throw new CatsCustomException(
                    e,
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    "Failed to execute search request: " + e.getMessage()
            );
        }
    }

    @Override
    public Map<String, Object> getLogIngestionVolumes(LogDashboardRequestDTO logDashboardRequestDTO, Integer interval) {

        List<String> indices = logDashboardRequestDTO.getDateLakeIndexNames();
        if (indices == null || indices.isEmpty()) {
            throw new IllegalArgumentException("Index list cannot be empty");
        }
        try {
            GetAliasesRequest request = new GetAliasesRequest(indices.toArray(new String[0]));
            GetAliasesResponse response = restHighLevelClient.indices().getAlias(request, RequestOptions.DEFAULT);
            Map<String, String> indexToAlias = new HashMap<>();
            response.getAliases().forEach((indexName, aliasMetadataSet) -> {
                for (AliasMetadata aliasMetadata : aliasMetadataSet) {
                    indexToAlias.put(indexName, aliasMetadata.alias());
                }
            });

            String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(logDashboardRequestDTO.getStartTime());
            String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(logDashboardRequestDTO.getEndTime());

            RangeQueryBuilder timeRangeQuery = QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime);
            BoolQueryBuilder query = QueryBuilders.boolQuery().must(timeRangeQuery);

            TermsAggregationBuilder byIndexAgg = AggregationBuilders.terms("by_index").field("_index").size(indices.size());

            int resolvedInterval = resolveInterval(startTime, endTime, interval);
            DateHistogramAggregationBuilder timeHistogram = AggregationBuilders.dateHistogram("time_windows").field("timestamp").fixedInterval(DateHistogramInterval.seconds(resolvedInterval)).minDocCount(0).subAggregation(byIndexAgg);

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().query(query).aggregation(timeHistogram).size(0);
            SearchRequest searchRequest = new SearchRequest(indices.toArray(new String[0]));
            searchRequest.source(sourceBuilder);

            SearchResponse esResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            ParsedDateHistogram histogram = esResponse.getAggregations().get("time_windows");

            Map<Long, Map<String, Long>> data = new LinkedHashMap<>();

            for (Histogram.Bucket bucket : histogram.getBuckets()) {

                ZonedDateTime zdt = (ZonedDateTime) bucket.getKey();
                long windowStartMillis = zdt.toInstant().toEpochMilli();
                Map<String, Long> indexCounts = new HashMap<>();
                for (String index : indices) {
                    indexCounts.put(index, 0L);
                }

                ParsedStringTerms indexAgg = bucket.getAggregations().get("by_index");

                for (Terms.Bucket indexBucket : indexAgg.getBuckets()) {
                    String indexName = indexBucket.getKeyAsString();
                    String alias = indexToAlias.getOrDefault(indexName, indexName);
                    indexCounts.put(
                            alias,
                            indexBucket.getDocCount()
                    );
                }

                data.put(windowStartMillis, indexCounts);
            }
            Map<String, Object> responseMap = new LinkedHashMap<>();
            responseMap.put("startTime", startTime);
            responseMap.put("endTime", endTime);
            responseMap.put("intervalSeconds", interval);
            responseMap.put("data", data);

            System.out.println(responseMap.toString());
            return responseMap;

        } catch (IOException e) {
            throw new RuntimeException("Elasticsearch query failed", e);
        }
    }

    @Override
    public Map<String, Object> getActiveLogPercentage(LogDashboardRequestDTO logDashboardRequestDTO, int intervalSeconds) {

        List<String> indices = logDashboardRequestDTO.getDateLakeIndexNames();
        if (indices == null || indices.isEmpty()) {
            throw new IllegalArgumentException("Index list cannot be empty");
        }

        int totalIndexes = indices.size();

        try {
            GetAliasesRequest request = new GetAliasesRequest(indices.toArray(new String[0]));
            GetAliasesResponse response = restHighLevelClient.indices().getAlias(request, RequestOptions.DEFAULT);
            Map<String, String> indexToAlias = new HashMap<>();
            response.getAliases().forEach((indexName, aliasMetadataSet) -> {
                for (AliasMetadata aliasMetadata : aliasMetadataSet) {
                    indexToAlias.put(indexName, aliasMetadata.alias());
                }
            });

            String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(logDashboardRequestDTO.getStartTime());
            String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(logDashboardRequestDTO.getEndTime());
            RangeQueryBuilder timeQuery = QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime);

            int resolvedInterval = resolveInterval(startTime, endTime, intervalSeconds);
            DateHistogramAggregationBuilder timeAgg = AggregationBuilders.dateHistogram("time_windows").field("timestamp").fixedInterval(DateHistogramInterval.seconds(resolvedInterval)).minDocCount(0);
            TermsAggregationBuilder indexAgg = AggregationBuilders.terms("by_index").field("_index").size(totalIndexes);
            timeAgg.subAggregation(indexAgg);


            SearchSourceBuilder source = new SearchSourceBuilder().query(timeQuery).aggregation(timeAgg).size(0);
            SearchRequest searchRequest = new SearchRequest(indices.toArray(new String[0])).source(source);
            SearchResponse esResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            List<Map<String, Object>> buckets = new ArrayList<>();

            ParsedDateHistogram histogram = esResponse.getAggregations().get("time_windows");

            for (Histogram.Bucket bucket : histogram.getBuckets()) {

                long bucketTime = ((ZonedDateTime) bucket.getKey()).toInstant().toEpochMilli();

                ParsedStringTerms indexTerms = bucket.getAggregations().get("by_index");

                int indexesWithData = indexTerms.getBuckets().size();

                double percentage = ((double) indexesWithData / totalIndexes) * 100;

                Map<String, Object> entry = new HashMap<>();
                entry.put("timestamp", bucketTime);
                entry.put("indexesWithData", indexesWithData);
                entry.put("totalIndexes", totalIndexes);
                entry.put("percentage", Math.round(percentage * 100.0) / 100.0);

                buckets.add(entry);
            }

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("startTime", logDashboardRequestDTO.getStartTime());
            responseMap.put("endTime", logDashboardRequestDTO.getEndTime());
            responseMap.put("intervalSeconds", intervalSeconds);
            responseMap.put("data", buckets);

            return responseMap;
        } catch (IOException e) {
            throw new RuntimeException("Elasticsearch query failed", e);
        }


    }


}

