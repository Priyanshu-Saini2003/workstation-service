package com.in2it.cats.workstation.serviceImpl;

import com.corundumstudio.socketio.SocketIOClient;
import com.in2it.cats.workstation.component.CryptoConfig;
import com.in2it.cats.workstation.component.CryptoUtil;
import com.in2it.cats.workstation.component.SocketComponent;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.service.SocketService;
import com.in2it.cats.workstation.service.WorkStationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermsQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SocketServiceImpl implements SocketService {

    private static final Logger LOG = LogManager.getLogger(SocketServiceImpl.class);

    @Autowired
    RestHighLevelClient restHighLevelClient;

    @Autowired
    WorkStationService workStationService;

    @Autowired
    CryptoUtil cryptoUtil;

    @Override
    public Map<String, Object> getLiveData(ElasticDTO elasticDTO, String room) {
        Map<String, Object> response = new HashMap<>();
        // on the basis of start end
        long before = elasticDTO.getEndTime() - elasticDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
        LOG.info("FE passed time {} {} {} for the logs screen", elasticDTO.getStartTime(), elasticDTO.getEndTime(), starTime);
        // indices from both lake + warehouse
        Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);
//        response.put("rows", List.of());
        response.put("graph", List.of());
        if (elasticDTO.isGroup()) {
            createGroupObject(elasticDTO);
        }
        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.size(500);
            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            // timestamp filter
            boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
            // search text
            if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
                boolQuery.must(QueryBuilders.wildcardQuery("message", "*" + elasticDTO.getSearchText() + "*"));
            }
            // filters
            if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
                QueryBuilder filterQuery = buildQuery(elasticDTO, starTime);
                boolQuery.must(filterQuery);
            }
            // headers filtering
            if (elasticDTO.getHeaders() != null && !elasticDTO.getHeaders().isEmpty()) {
                for (Map.Entry<String, Set<String>> headerEntry : elasticDTO.getHeaders().entrySet()) {
                    String headerName = headerEntry.getKey();
                    Set<String> headerValues = headerEntry.getValue();
                    if (headerValues != null && !headerValues.isEmpty()) {
                        TermsQueryBuilder headerTermsQuery =
                                QueryBuilders.termsQuery(headerName, headerValues);
                        boolQuery.must(headerTermsQuery);
                    }
                }
            }
            searchSourceBuilder.query(boolQuery);
            searchRequest.source(searchSourceBuilder);
            LOG.info("Search text : {}", searchRequest.toString());
            try {
                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                LOG.info("1st phase completed");
                Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
                LOG.info("extracted response object created");
                LOG.info("extracted response object size : {}",extractedResponse.size());
                if (!extractedResponse.isEmpty()) {
                    List<Map<String, Object>> entryList = new ArrayList<>();
                    for (Map.Entry<String, List<Map<String, Object>>> entry : extractedResponse.entrySet()) {
                        entryList.addAll(entry.getValue());
                    }
//                    response.put("rows", entryList);
                    LOG.info("size of elastic data fetched {} for logs screen",entryList.size());
                    // graph building
                    GraphsSpecificDTO graphsSpecificDTO = new GraphsSpecificDTO();
                    graphsSpecificDTO.setDataLakeIds(new ArrayList<>(elasticDTO.getDataLake()));
                    graphsSpecificDTO.setDataWarehouseIds(elasticDTO.getDataWarehouse().stream().toList());
                    graphsSpecificDTO.setDateLakeIndexNames(elasticDTO.getDateLakeIndexNames().stream().toList());
                    graphsSpecificDTO.setDateWarehouseIndexNames(elasticDTO.getDateWarehouseIndexNames().stream().toList());
                    graphsSpecificDTO.setStartTime(instant.toEpochMilli());
                    graphsSpecificDTO.setEndTime(instant.plusMillis(before).toEpochMilli());
                    List<GraphDetailsDTO> graphList = workStationService.getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO, 30);
                    response.put("graph", graphList);
                }
            } catch (Exception e) {
                LOG.error("exception occurred : {}",e.getCause());
                LOG.error("exception occurred message : {}",e.getMessage());
                LOG.error("exception occurred complete message : {}",e);
            }
        }
        LOG.info("sending response to room {} ",room);
        return response;
    }


    private void createGroupObject(ElasticDTO elasticDTO) {
        LinkedHashMap<String, List<ElasticSearchFilterDTO>> logicalElasticFilterDTO = new LinkedHashMap<>();
        List<ElasticSearchFilterGroupDTO> myElasticSearchFilterGroupDTOS = new ArrayList<>();

        Map<String, List<ElasticSearchFilterDTO>> fieldValueMap = new HashMap<>();
        ElasticSearchFilterGroupDTO elasticSearchFilterGroupDTO = elasticDTO.getFilters().get(0);

        String operator = null;
        for (ElasticSearchFilterDTO elasticSearchFilterDTO : elasticSearchFilterGroupDTO.getFilters()) {
            String enumValue = elasticSearchFilterDTO.getLogical().toString();

            if (fieldValueMap.containsKey(enumValue)) {
                List<ElasticSearchFilterDTO> fieldValueDTOList = fieldValueMap.get(enumValue);
                fieldValueDTOList.add(elasticSearchFilterDTO);
                fieldValueMap.put(enumValue, fieldValueDTOList);
            } else {
                List<ElasticSearchFilterDTO> fieldValueDTOList = new ArrayList<>();
                fieldValueDTOList.add(elasticSearchFilterDTO);
                fieldValueMap.put(enumValue, fieldValueDTOList);
            }


            if(operator!=null&&!operator.equals(enumValue)){
                ElasticSearchFilterGroupDTO createGroup=new ElasticSearchFilterGroupDTO();
                List<ElasticSearchFilterDTO> fieldValueDTOList =fieldValueMap.get(operator);
                createGroup.setFilters(fieldValueDTOList);
                createGroup.setLogical(LogicalEnum.valueOf(operator));
                myElasticSearchFilterGroupDTOS.add(createGroup);
            }
            operator=enumValue;

        }

        //for last group
        ElasticSearchFilterGroupDTO createGroup=new ElasticSearchFilterGroupDTO();
        List<ElasticSearchFilterDTO> fieldValueDTOList =fieldValueMap.get(operator);
        createGroup.setFilters(fieldValueDTOList);
        createGroup.setLogical(LogicalEnum.valueOf(operator));
        myElasticSearchFilterGroupDTOS.add(createGroup);

        //final ElasticSearchFilterGroupDTO object of outer class
        ElasticSearchFilterGroupDTO finalDTO=new ElasticSearchFilterGroupDTO();
        finalDTO.setGroups(myElasticSearchFilterGroupDTOS);
        finalDTO.setLogical(LogicalEnum.valueOf(operator));

        //final List<ElasticSearchFilterGroupDTO> object of outer class
        List<ElasticSearchFilterGroupDTO> finalOuterList=new ArrayList<>();
        finalOuterList.add(finalDTO);
        elasticDTO.setFilters(finalOuterList);

        fieldValueMap.clear();
    }
    private QueryBuilder buildQuery(ElasticDTO elasticDTO, String startTime) {
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime));

        if (elasticDTO.getFilters() != null) {
            for (ElasticSearchFilterGroupDTO group : elasticDTO.getFilters()) {
                QueryBuilder groupQuery = buildGroupQuery(group);
                applyLogicalOperator(boolQuery, group.getLogical(), groupQuery);
            }
        }
        return boolQuery;
    }

    private QueryBuilder buildGroupQuery(ElasticSearchFilterGroupDTO group) {
        BoolQueryBuilder groupQuery = QueryBuilders.boolQuery();

        if (group.getFilters() != null) {
            for (ElasticSearchFilterDTO filter : group.getFilters()) {
                QueryBuilder conditionQuery = buildConditionQuery(filter);
                applyLogicalOperator(groupQuery, group.getLogical(), conditionQuery);
            }
        }

        if (group.getGroups() != null) {
            for (ElasticSearchFilterGroupDTO subgroup : group.getGroups()) {
                QueryBuilder subgroupQuery = buildGroupQuery(subgroup);
                applyLogicalOperator(groupQuery, subgroup.getLogical(), subgroupQuery);
            }
        }
        return groupQuery;
    }

    private QueryBuilder buildConditionQuery(ElasticSearchFilterDTO filter) {
        String field = filter.getField();
        String value = filter.getValue();

        if (field.startsWith("contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("equals:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_equals:")) {
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("matches:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        }else if (field.startsWith("does_not_matches:")) {
            return   QueryBuilders.boolQuery()
                    .mustNot(QueryBuilders.matchQuery(field.split(":")[1], value));
        }else if (field.startsWith("greater_than_or_equals:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .gte(value);
        }else if (field.startsWith("less_than_or_equals:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .lte(value);
        }else if (field.startsWith("greater_than:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .gt(value);
        }else if (field.startsWith("less_than:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .lt(value);
        }else if (field.startsWith("exists:")) {
            return QueryBuilders.existsQuery(field.split(":")[1]);
        } else {
            return QueryBuilders.matchQuery(field, value);
        }
    }


    private void applyLogicalOperator(BoolQueryBuilder boolQuery, LogicalEnum logical, QueryBuilder query) {
        switch (logical) {
            case AND:
                boolQuery.must(query);
                break;
            case OR:
                boolQuery.should(query);
                break;
            case NOT:
                boolQuery.mustNot(query);
                break;
        }
    }

    public Map<String, List<Map<String, Object>>> extractDataFromSearchResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = extractUserResponse(searchResponse);
        return indexDocumentsResponse;
    }

    private Map<String, List<Map<String, Object>>> extractUserResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = new HashMap<>();
        SearchHit[] searchHitsArray = searchResponse.getHits().getHits();
        List<Map<String, Object>> dataLakeIndexList = new ArrayList<>();
        List<Map<String, Object>> dataWareHouseIndexList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");

        for (SearchHit hit : searchHitsArray) {
            Map<String, Object> hitMap = hit.getSourceAsMap();
            HashMap<String, Object> docMap = new HashMap<>();
            docMap.put("logId", hitMap.get("logid"));
            String indexName = hit.getIndex().toUpperCase();
            docMap.put("indexName", indexName);
            String timestamp = hitMap.get("timestamp").toString();
            if (!timestamp.endsWith("Z")) {
                timestamp = timestamp + "Z";
            }
            Instant instant = Instant.parse(timestamp);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));

            docMap.put("timestamp", dateTime.format(formatter));
            docMap.put("message", hitMap.get("message"));
            docMap.putAll(hitMap);
            docMap.remove("logid");
            Map<String, Object> decryptFieldsMap = cryptoUtil.decryptFields(docMap,Set.of("message"));
            if (indexName.startsWith("DW-")) {
                dataWareHouseIndexList.add(decryptFieldsMap);
            } else {
                dataLakeIndexList.add(decryptFieldsMap);
            }
        }
        if (!dataWareHouseIndexList.isEmpty()) {
            indexDocumentsResponse.put("dataWarehouse", dataWareHouseIndexList);
        }
        if (!dataLakeIndexList.isEmpty()) {
            indexDocumentsResponse.put("dataLake", dataLakeIndexList);
        }
        return indexDocumentsResponse;
    }

    private String getAllIndexNames(Set<String> indexList) {
        StringBuffer indices = new StringBuffer();
        for (String index : indexList) {
            indices.append(index.toLowerCase() + ",");
        }
        if (indices.length() > 0) {
            indices.deleteCharAt(indices.length() - 1);
        }
        return indices.toString();
    }


    @Override
    public Map<String, Object> getPaginatedLogs(ElasticDTO elasticDTO) {

        Map<String, Object> response = new HashMap<>();
        // on the basis of start end
        long before = elasticDTO.getEndTime() - elasticDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
        LOG.info("FE passed time {} {} {} for the logs screen", elasticDTO.getStartTime(), elasticDTO.getEndTime(), starTime);
        // indices from both lake + warehouse
        Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);
        response.put("rows", List.of());
        response.put(Constants.TOTAL_COUNT, 0);

        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.from(elasticDTO.getSize()*elasticDTO.getPage());
            searchSourceBuilder.size(elasticDTO.getSize());
            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            // timestamp filter
            boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
            // search text
            if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
                boolQuery.must(QueryBuilders.wildcardQuery("message", "*" + elasticDTO.getSearchText() + "*"));
            }
            // filters
            if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
                QueryBuilder filterQuery = buildQuery(elasticDTO, starTime);
                boolQuery.must(filterQuery);
            }
            // headers filtering
            if (elasticDTO.getHeaders() != null && !elasticDTO.getHeaders().isEmpty()) {
                for (Map.Entry<String, Set<String>> headerEntry : elasticDTO.getHeaders().entrySet()) {
                    String headerName = headerEntry.getKey();
                    Set<String> headerValues = headerEntry.getValue();
                    if (headerValues != null && !headerValues.isEmpty()) {
                        TermsQueryBuilder headerTermsQuery =
                                QueryBuilders.termsQuery(headerName, headerValues);
                        boolQuery.must(headerTermsQuery);
                    }
                }
            }
            searchSourceBuilder.query(boolQuery);
            searchRequest.source(searchSourceBuilder);
            LOG.info("Search text : {}", searchRequest.toString());
            try {
                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
                if (!extractedResponse.isEmpty()) {
                    List<Map<String, Object>> entryList = new ArrayList<>();
                    for (Map.Entry<String, List<Map<String, Object>>> entry : extractedResponse.entrySet()) {
                        entryList.addAll(entry.getValue());
                    }
                    response.put("rows", entryList);

                }
                response.put(Constants.TOTAL_COUNT, searchResponse.getHits().getTotalHits().value);
            } catch (Exception e) {
                LOG.error("exception occurred : {}",e.getCause());
                LOG.error("exception occurred message : {}",e.getMessage());
                LOG.error("exception occurred complete message : {}",e);
            }
        }
        return response;


    }
}
