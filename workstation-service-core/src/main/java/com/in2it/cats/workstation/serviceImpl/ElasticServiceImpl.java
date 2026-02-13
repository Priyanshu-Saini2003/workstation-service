package com.in2it.cats.workstation.serviceImpl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;
import com.in2it.cats.workstation.model.GraphsSpecificDTO;
import com.in2it.cats.workstation.repository.AdapterRepository;
import com.in2it.cats.workstation.repository.DataLakeCategoryMasterRepository;
import com.in2it.cats.workstation.repository.DataWarehouseMasterRepository;
import com.in2it.cats.workstation.repository.MappingOfIndexRepository;
import com.in2it.cats.workstation.repository.PipelineRepository;
import com.in2it.cats.workstation.repository.ProtocolRepository;
import com.in2it.cats.workstation.repository.SourceConnectorRepo;
import com.in2it.cats.workstation.repository.SubDomainRepository;
import com.in2it.cats.workstation.repository.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.service.ElasticService;
import com.in2it.cats.workstation.service.WorkStationService;

@Service
public class ElasticServiceImpl implements ElasticService {

    private static final Logger LOG = LogManager.getLogger(ElasticServiceImpl.class);

    @Autowired
    RestHighLevelClient restHighLevelClient;
    @Autowired
    MappingOfIndexRepository mappingOfIndexRepository;
    @Autowired
    WarehouseIndexSetRepository warehouseIndexSetRepository;
    @Autowired
    PipelineRepository pipelineRepository;
    @Autowired
    DataWarehouseMasterRepository dataWarehouseMasterRepository;
    @Autowired
    DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
    @Autowired
    MongoTemplate mongoTemplate;
    @Autowired
    SourceConnectorRepo sourceConnectorRepository;
    @Autowired
    ProtocolRepository protocolRepository;
    @Autowired
    SubDomainRepository subDomainRepository;
    @Autowired
    AdapterRepository adapterRepository;
    @Autowired
    WorkStationService workStationService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public void getLiveData(ElasticDTO elasticDTO,String userId,String sessionId) {

        Instant instant = Instant.now().minusMillis(120000);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;
        String starTime = instant.atOffset(ZoneOffset.UTC).format(formatter);

        Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);

        Map<String, Object> response = new HashMap<>();
        response.put("rows", List.of());
        response.put("graph", List.of());


        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            searchSourceBuilder.size(50);//fetching data in chunks

            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
//                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message.keyword", "*" + (elasticDTO.getSearchText()) + "*"));
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message", "*" + (elasticDTO.getSearchText()) + "*"));

                boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
                searchSourceBuilder.query(boolQuery);
            } else if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
                QueryBuilder queryBuilder = buildQuery(elasticDTO, starTime);
                searchSourceBuilder.query(queryBuilder);
            } else {
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));
                searchSourceBuilder.query(boolQuery);
            }
            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = null;
            LOG.info("Search text : {}", searchRequest.toString());
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (Exception e) {
                throw new CatsCustomException(e, org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.toString(), "validate.inputs");
            }
            SearchHits searchHits = searchResponse.getHits();
            Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
            if (!extractedResponse.isEmpty()) {
                List<Map<String,Object>> entryList=new ArrayList<>();
                for(Map.Entry<String, List<Map<String, Object>>> entry:extractedResponse.entrySet()){
                    entryList.addAll(entry.getValue());
                }
                response.put("rows", entryList);
                GraphsSpecificDTO graphsSpecificDTO=new GraphsSpecificDTO();
                graphsSpecificDTO.setDataLakeIds(elasticDTO.getDataLake().stream().toList());
                graphsSpecificDTO.setDataWarehouseIds(elasticDTO.getDataWarehouse().stream().toList());
                graphsSpecificDTO.setDateLakeIndexNames(elasticDTO.getDateLakeIndexNames().stream().toList());
                graphsSpecificDTO.setDateWarehouseIndexNames(elasticDTO.getDateWarehouseIndexNames().stream().toList());
                graphsSpecificDTO.setStartTime(elasticDTO.getStartTime());

                List<GraphDetailsDTO> graphList =workStationService.getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO,30);
                response.put("graph",graphList);
                notifyClients(userId, sessionId,response);
            }
        }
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
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_equals:")) {
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("exists:")) {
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

            if (indexName.startsWith("DW_")) {
                dataWareHouseIndexList.add(docMap);
            } else {
                dataLakeIndexList.add(docMap);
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


    public void notifyClients(String userId, String sessionId,Map<String,Object> message) {
        String destination = "/topic/notifications/"+userId+"/"+sessionId;
        messagingTemplate.convertAndSend(destination, message);
    }
}
