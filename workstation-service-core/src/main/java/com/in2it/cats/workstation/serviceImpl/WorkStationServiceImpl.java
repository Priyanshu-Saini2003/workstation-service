package com.in2it.cats.workstation.serviceImpl;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.model.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.admin.indices.create.CreateIndexRequest;
import org.elasticsearch.action.admin.indices.create.CreateIndexResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.DeleteByQueryRequest;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.MultiBucketsAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite;
import org.elasticsearch.search.aggregations.bucket.composite.TermsValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.elastic.module.model.AfterKeySearchResponseDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;
import com.in2it.cats.workstation.entity.DataLakeCategoryMaster;
import com.in2it.cats.workstation.entity.DataWarehouseMaster;
import com.in2it.cats.workstation.entity.HeaderEntity;
import com.in2it.cats.workstation.entity.MappingOfIndexEntity;
import com.in2it.cats.workstation.entity.PipelineEntity;
import com.in2it.cats.workstation.entity.ProtocolEntity;
import com.in2it.cats.workstation.entity.SourceConnector;
import com.in2it.cats.workstation.entity.SubDomainEntity;
import com.in2it.cats.workstation.entity.TenantAdapterEntity;
import com.in2it.cats.workstation.entity.WarehouseIndexSet;
import com.in2it.cats.workstation.entity.WorkStationSearchQueryEntity;
import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.repository.AdapterRepository;
import com.in2it.cats.workstation.repository.DataLakeCategoryMasterRepository;
import com.in2it.cats.workstation.repository.DataWarehouseMasterRepository;
import com.in2it.cats.workstation.repository.HeaderRepository;
import com.in2it.cats.workstation.repository.MappingOfIndexRepository;
import com.in2it.cats.workstation.repository.PipelineRepository;
import com.in2it.cats.workstation.repository.ProtocolRepository;
import com.in2it.cats.workstation.repository.SourceConnectorRepo;
import com.in2it.cats.workstation.repository.SubDomainRepository;
import com.in2it.cats.workstation.repository.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.repository.WorkStationRepository;
import com.in2it.cats.workstation.service.WorkStationService;


@Service
public class WorkStationServiceImpl implements WorkStationService {

    private static final Logger LOG = LogManager.getLogger(WorkStationServiceImpl.class);

    @Autowired
    WorkStationRepository workStationRepository;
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
    ObjectMapper objectMapper;
    @Autowired
    HeaderRepository headerRepository;
    @Autowired
    ModelMapper mapper;

    @Autowired
    ElasticSearchService elasticSearchService;


    /**
     * API to save Query with timestamp
     *
     * @param workStationSearchQueryDTO
     * @return
     */
    @Override
    public ResponseDTO saveSearchQuery(WorkStationSearchQueryDTO workStationSearchQueryDTO) {
        try {
            // search for index on elastic
            GetIndexRequest getIndexRequest = new GetIndexRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
            boolean indexExists = restHighLevelClient.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
            // if index is not present then create one
            if (!indexExists) {
                CreateIndexRequest request = new CreateIndexRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
                request.settings(Settings.builder().put(Constants.NUMBER_OF_SHARDS, Constants.SHARDS).put(Constants.NUMBER_OF_REPLICAS, Constants.REPLICAS).put(Constants.INDEX_REFRESH_INTERVAL, Constants.REFRESH_INTERVAL + "ms").put(Constants.INDEX_MAX_RESULT_WINDOW, 10000).put(Constants.INDEX_TRANSLOG_DURABILITY, "async").put(Constants.INDEX_MERGE_POLICY, Constants.MAXSEGMENTS + "gb"));
                CreateIndexResponse indexResponse = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
            }
            SearchRequest searchRequest = new SearchRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
//            sourceBuilder.query(QueryBuilders.termQuery("queryName.keyword", workStationSearchQueryDTO.getQueryName()));
            sourceBuilder.query(QueryBuilders.termQuery("queryName", workStationSearchQueryDTO.getQueryName()));
            sourceBuilder.size(1);
            searchRequest.source(sourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            if (searchResponse.getHits().getTotalHits().value > 0) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.QUERY_NAME_NOT_UNIQUE), HttpStatus.BAD_REQUEST.toString(), "query.name.not.unique");
            }
            WorkStationSearchQueryEntity workStationSearchQueryEntity = new WorkStationSearchQueryEntity();
            BeanUtils.copyProperties(workStationSearchQueryDTO, workStationSearchQueryEntity);
            if (workStationSearchQueryDTO.getGroups() != null || workStationSearchQueryDTO.getFilters() != null) {
                workStationSearchQueryEntity.setFilters(buildFilterGroup(workStationSearchQueryDTO));
            }
            String currentTime = Instant.now().toString();
            if (workStationSearchQueryEntity.getCreatedDate() == null) {
                workStationSearchQueryEntity.setCreatedDate(currentTime);
            }
            workStationSearchQueryEntity.setUpdatedDate(currentTime);
            String jsonString = objectMapper.writeValueAsString(workStationSearchQueryEntity);
            IndexRequest indexRequest = new IndexRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
            indexRequest.source(jsonString, XContentType.JSON);
            restHighLevelClient.index(indexRequest, RequestOptions.DEFAULT);
            Map<String, String> finalresponse = new HashMap<>();
            finalresponse.put(Constants.MESSAGE, "Saved Query");
            finalresponse.put("description", "Your query has been saved is now available for future use");
            return new ResponseDTO(true, finalresponse, null);
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.FAILED_ELASTICSEARCH), HttpStatus.BAD_REQUEST.toString(), "fail.to.save.query");
        }
    }

    /**
     * These method will build the group based on headers selected and then grouping
     * them with operators
     *
     * @param dto
     * @return
     */
    private WorkStationSearchQueryEntity.ElasticSearchFilterGroup buildFilterGroup(WorkStationSearchQueryDTO dto) {
        WorkStationSearchQueryEntity.ElasticSearchFilterGroup group = new WorkStationSearchQueryEntity.ElasticSearchFilterGroup();
        group.setLogical(dto.getLogical());

        if (dto.getGroups() != null) {
            group.setGroups(dto.getGroups().stream().map(this::buildFilterGroup).collect(Collectors.toList()));
        }

        if (dto.getFilters() != null) {
            List<WorkStationSearchQueryEntity.ElasticSearchFilter> filters = dto.getFilters().stream().map(filterDto -> {
                WorkStationSearchQueryEntity.ElasticSearchFilter filter = new WorkStationSearchQueryEntity.ElasticSearchFilter();
                filter.setField(filterDto.getField());
                filter.setValue(filterDto.getValue());
                return filter;
            }).collect(Collectors.toList());
            group.setFilters(filters);
        }

        return group;
    }

    /**
     * These method is use to get the graph
     *
     * @param requestData
     * @param interval
     * @return
     */
    @Override
    public List<GraphDetailsDTO> getDataBySourceIdForGraphicalRepresentation(GraphsSpecificDTO requestData, Integer interval) {
        Set<String> indices = new HashSet<>();
        List<String> dataLakeIds = requestData.getDataLakeIds();
        List<String> dateLakeIndexNames = requestData.getDateLakeIndexNames();
        List<GraphDetailsDTO> resultList = new ArrayList<>();

        if ((dataLakeIds != null && !dataLakeIds.isEmpty()) && (dateLakeIndexNames != null && !dateLakeIndexNames.isEmpty())) {
            indices.addAll(dateLakeIndexNames);
        }


        List<String> dataWarehouseIds = requestData.getDataWarehouseIds();
        List<String> dateWareHouseIndexName = requestData.getDateWarehouseIndexNames();
        if ((dataWarehouseIds != null && !dataWarehouseIds.isEmpty()) && (dateWareHouseIndexName != null && !dateWareHouseIndexName.isEmpty())) {
            indices.addAll(dateWareHouseIndexName);
        }

        if (indices.isEmpty()) {
            LOG.info("indexes details are not provided , passed empty list");
            return resultList;
        }

        List<String> indicesListToLowerCase = indices.stream().map(String::toLowerCase).collect(Collectors.toList());
        List<SearchRequest> searchRequests = createBatchSearchRequests(indicesListToLowerCase, requestData.getStartTime(), requestData.getEndTime(), requestData.getKey(), interval);


        for (SearchRequest searchRequest : searchRequests) {
            try {
                resultList.addAll(executeSearch(searchRequest));
            } catch (Exception e) {
                //throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Failed to execute search request for indices: " + String.join(", ", searchRequest.indices()) + ". Error: " + e.getMessage() + ". Please check the Elasticsearch server");
                LOG.error("exception occurred while creating the graph details for logs screen :{} ",e.getMessage());
            }
        }

        return resultList;
    }

    public List<SearchRequest> createBatchSearchRequests(List<String> indices, long startTime, long endTime, String key, int interval) {
        List<SearchRequest> requests = new ArrayList<>();
        SearchRequest searchRequest = new SearchRequest(indices.toArray(new String[0]));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String starTime1 = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
        String endTime1 = null;
        if (endTime != 0L) {
            endTime1 = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);
        }
        if (starTime1 != null && endTime1 != null) {
            boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(starTime1).lte(endTime1));
        } else {
            boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(starTime1));
        }
        try {
            DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            LocalDateTime start = LocalDateTime.parse(starTime1, FORMATTER);
            DateTimeFormatter formatter = null;
            if (endTime1 == null) {
                Instant instant = Instant.now().minusMillis(120000);
                // formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneId.of("UTC"));
                endTime1 = instant.atOffset(ZoneOffset.UTC).format(FORMATTER);

            } else {

            }
            LocalDateTime end = LocalDateTime.parse(endTime1, FORMATTER);
            long durationInSeconds = Duration.between(start, end).getSeconds();
            interval = (int) Math.max(1, durationInSeconds / 10);
        } catch (Exception e) {
            System.err.println("Error parsing date: " + e.getMessage());
        }
        if (key != null && !key.isEmpty()) {
            boolQuery.must(QueryBuilders.matchQuery("message", key));
        }
        DateHistogramAggregationBuilder aggregation = AggregationBuilders.dateHistogram("by_interval").field("timestamp").fixedInterval(DateHistogramInterval.seconds(interval)).minDocCount(1);
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.aggregation(aggregation);
        searchRequest.source(searchSourceBuilder);
        requests.add(searchRequest);
        return requests;
    }

    private List<GraphDetailsDTO> executeSearch(SearchRequest searchRequest) {
        List<GraphDetailsDTO> resultList = null;
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            ParsedDateHistogram dateHistogram = searchResponse.getAggregations().get("by_interval");
            resultList = new ArrayList<>();

            for (MultiBucketsAggregation.Bucket bucket : dateHistogram.getBuckets()) {
                GraphDetailsDTO graphDetailsDTO = new GraphDetailsDTO();
                String keyAsString = bucket.getKeyAsString();
                long millis = ZonedDateTime.parse(keyAsString).toInstant().toEpochMilli();
                graphDetailsDTO.setCount(bucket.getDocCount());
                graphDetailsDTO.setTimestamp(millis);
                graphDetailsDTO.setOriginalTimeFormat(keyAsString);
                resultList.add(graphDetailsDTO);
            }
        } catch (IOException e) {
            LOG.error(" ****&*&&&&&&&&&&&*&***************&*&***********exception on graphical represesntaion data {}",e.getMessage());
        }

        return resultList;
    }


    /**
     * These method is use to get the data warehouse index dropdown
     *
     * @param dataWareHouseDTO
     * @return
     */
    @Override
    public ResponseDTO getDataWarehouseIndex(DataWareHouseDTO dataWareHouseDTO) {
        List<DataWarehouseMaster> dataWarehouseMasters = dataWarehouseMasterRepository.findAllById(dataWareHouseDTO.getDataWareHouseIds());
        List<WarehouseIndexSet> warehouseIndexSets = warehouseIndexSetRepository.findAllByWarehouseId(dataWareHouseDTO.getDataWareHouseIds());

        Map<String, Set<String>> warehouseToIndexes = new HashMap<>();

        for (WarehouseIndexSet set : warehouseIndexSets) {
            warehouseToIndexes.computeIfAbsent(set.getWarehouseId(), k -> new HashSet<>())
                    .addAll(set.getIndicesList().stream().map(mapping -> mapping.getAlias())
                            .collect(Collectors.toSet()));
        }
        List<LinkedHashMap<String, List<String>>> responseList = dataWarehouseMasters.stream().filter(master -> warehouseToIndexes.containsKey(master.getId())).map(master -> {
            LinkedHashMap<String, List<String>> titleToIndexMap = new LinkedHashMap<>();
            titleToIndexMap.put(master.getTitle(), new ArrayList<>(warehouseToIndexes.get(master.getId())));
            return titleToIndexMap;
        }).collect(Collectors.toList());

        return new ResponseDTO(true, responseList, null);
    }


    /**
     * These method is to get the dropdown of datalake
     *
     * @param dataLakeDTO
     * @return
     */
    @Override
    public ResponseDTO getDataLakeIndexDropDown(DataLakeDTO dataLakeDTO) {
        List<DataLakeCategoryMaster> dataLakeCategoryMasters =
                dataLakeCategoryMasterRepository.findAllById(dataLakeDTO.getDataLakeIds());
        List<MappingOfIndexEntity> mappingOfIndexEntities = mappingOfIndexRepository.findByDataLakeIdInAndIsDeleted(dataLakeDTO.getDataLakeIds(),false);
        Map<String, List<String>> dataLakeToIndexes = new HashMap<>();
        for (MappingOfIndexEntity entity : mappingOfIndexEntities) {
            List<String> friendlyNames = entity.getMappingIndexWithConnectionInfo().stream()
                    .map(MappingOfIndexEntity.MappingIndexWithConnectionInfo::getFriendlyName)
                    .filter(Objects::nonNull)
                    .toList();
            dataLakeToIndexes.merge(entity.getDataLakeId(), new ArrayList<>(friendlyNames), (existing, newList) -> {existing.addAll(newList);return existing;});
        }
        List<LinkedHashMap<String, List<String>>> responseList = dataLakeCategoryMasters.stream()
                .filter(master -> dataLakeToIndexes.containsKey(master.getId()))
                .map(master -> {
                    LinkedHashMap<String, List<String>> titleToIndexMap = new LinkedHashMap<>();
                    titleToIndexMap.put(master.getTitle(), dataLakeToIndexes.get(master.getId()));
                    return titleToIndexMap;
                })
                .collect(Collectors.toList());

        return new ResponseDTO(true, responseList, null);
    }


    /**
     * These method is used for getting the work stations data from DB
     *
     * @param pageNumber
     * @param pageSize
     * @return
     */
    @Override
    public Map<String, Object> getAllWorkStation(int pageNumber, int pageSize, String name) {

        try {
            GetIndexRequest getIndexRequest = new GetIndexRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
            boolean indexExists = restHighLevelClient.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
            if (!indexExists) {
                Map<String, Object> result = new HashMap<>();
                result.put(Constants.DATA_LAKE_GET_ALL_DATA, new ArrayList<>());
                result.put(Constants.TOTAL_COUNT, 0);
                return result;
            }
            SearchRequest searchRequest = new SearchRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            int from = pageNumber * pageSize;
            sourceBuilder.from(from);
            sourceBuilder.size(pageSize);
            if (name != null && !name.isEmpty()) {
//                sourceBuilder.query(QueryBuilders.wildcardQuery("queryName.keyword", "*" + name + "*"));
                sourceBuilder.query(QueryBuilders.wildcardQuery("queryName", "*" + name + "*"));
            }
            searchRequest.source(sourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            long totalRecords = searchResponse.getHits().getTotalHits().value;
            List<WorkStationSearchQueryEntity> queries = new ArrayList<>();
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                WorkStationSearchQueryEntity entity = objectMapper.readValue(hit.getSourceAsString(), WorkStationSearchQueryEntity.class);
                queries.add(entity);
            }
            Map<String, Object> result = new HashMap<>();
            result.put(Constants.DATA_LAKE_GET_ALL_DATA, queries);
            result.put(Constants.TOTAL_COUNT, totalRecords);
            return result;
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.FAILED_ELASTICSEARCH), HttpStatus.BAD_REQUEST.toString(), "fail.to.get.all.data");
        }
    }

    /**
     * These method is used for deleting the work station data from DB
     *
     * @param queryName
     * @return
     */
    @Override
    public String deleteWorkStation(String queryName) {
        try {
            DeleteByQueryRequest request = new DeleteByQueryRequest(Constants.WORKSTATION_SAVE_QUERY_INDEX_NAME);
//            request.setQuery(QueryBuilders.termQuery("queryName.keyword", queryName));
            request.setQuery(QueryBuilders.termQuery("queryName", queryName));
            request.setMaxDocs(1);
            BulkByScrollResponse response = restHighLevelClient.deleteByQuery(request, RequestOptions.DEFAULT);

            long deletedDocs = response.getDeleted();
            if (deletedDocs > 0) {
                return "Successfully deleted the document with queryName: " + queryName;
            } else {
                throw new CatsCustomException(new IllegalArgumentException(Constants.WORKSTATION_IS_NULL), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
            }
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.FAILED_ELASTICSEARCH), HttpStatus.BAD_REQUEST.toString(), "fail.to.delete.query");
        }
    }

    @Override
    public Map<String, Object> searchV2(ElasticSearchV2DTO elasticDTO){

        Map<String, Object> response = new HashMap<>();
        response.put("total_count", 0);
        response.put("rows", List.of());

        SearchResponse searchResponse = elasticSearchService.searchV2(elasticDTO);

        SearchHits searchHits = searchResponse.getHits();
        response.put("total_count", searchHits.getTotalHits().value);
        Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
        if (!extractedResponse.isEmpty()) {
            List<Map<String, Object>> entryList = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : extractedResponse.entrySet()) {
                entryList.addAll(entry.getValue());
            }
            response.put("rows", entryList);
        }
        return response;
    }

    @Override
    public Map<String, Object> search(ElasticDTO elasticDTO) {

        Map<String, Object> response = new HashMap<>();
        response.put("total_count", 0);
        response.put("rows", List.of());
        if (elasticDTO.isGroup()) {
            createGroupObject(elasticDTO);
        }

        ElasticSearchDTO elasticSearchDTO = mapper.map(elasticDTO, ElasticSearchDTO.class);

        SearchResponse searchResponse = elasticSearchService.search(elasticSearchDTO);

        SearchHits searchHits = searchResponse.getHits();
        response.put("total_count", searchHits.getTotalHits().value);
        Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
        if (!extractedResponse.isEmpty()) {
            List<Map<String, Object>> entryList = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : extractedResponse.entrySet()) {
                entryList.addAll(entry.getValue());
            }
            response.put("rows", entryList);
            GraphsSpecificDTO graphsSpecificDTO = new GraphsSpecificDTO();
            graphsSpecificDTO.setDataLakeIds(elasticDTO.getDataLake().stream().toList());
            graphsSpecificDTO.setDataWarehouseIds(elasticDTO.getDataWarehouse().stream().toList());
            graphsSpecificDTO.setDateLakeIndexNames(elasticDTO.getDateLakeIndexNames().stream().toList());
            graphsSpecificDTO.setDateWarehouseIndexNames(elasticDTO.getDateWarehouseIndexNames().stream().toList());
            graphsSpecificDTO.setStartTime(elasticDTO.getStartTime());
            graphsSpecificDTO.setEndTime(elasticDTO.getEndTime());

            List<GraphDetailsDTO> graphList = getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO, 30);
            response.put("graph", graphList);
        }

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


            if (operator != null && !operator.equals(enumValue)) {
                ElasticSearchFilterGroupDTO createGroup = new ElasticSearchFilterGroupDTO();
                List<ElasticSearchFilterDTO> fieldValueDTOList = fieldValueMap.get(operator);
                createGroup.setFilters(fieldValueDTOList);
                createGroup.setLogical(LogicalEnum.valueOf(operator));
                myElasticSearchFilterGroupDTOS.add(createGroup);
            }
            operator = enumValue;

        }

        //for last group
        ElasticSearchFilterGroupDTO createGroup = new ElasticSearchFilterGroupDTO();
        List<ElasticSearchFilterDTO> fieldValueDTOList = fieldValueMap.get(operator);
        createGroup.setFilters(fieldValueDTOList);
        createGroup.setLogical(LogicalEnum.valueOf(operator));
        myElasticSearchFilterGroupDTOS.add(createGroup);

        //final ElasticSearchFilterGroupDTO object of outer class
        ElasticSearchFilterGroupDTO finalDTO = new ElasticSearchFilterGroupDTO();
        finalDTO.setGroups(myElasticSearchFilterGroupDTOS);
        finalDTO.setLogical(LogicalEnum.valueOf(operator));

        //final List<ElasticSearchFilterGroupDTO> object of outer class
        List<ElasticSearchFilterGroupDTO> finalOuterList = new ArrayList<>();
        finalOuterList.add(finalDTO);
        elasticDTO.setFilters(finalOuterList);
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

    /**
     * These method returns the dropdown of data lake master
     *
     * @return
     */
    @Override
    public ResponseDTO getDataLakeDropdown() {
        List<DataLakeCategoryMaster> dataLakeCategoryMasters = dataLakeCategoryMasterRepository.findAll();
        List<DataLakeMasterDTO> dataLakeDTOS = dataLakeCategoryMasters.stream().map(master -> {
            DataLakeMasterDTO dto = new DataLakeMasterDTO();
            dto.setId(master.getId());
            dto.setName(master.getTitle());
            return dto;
        }).collect(Collectors.toList());
        return new ResponseDTO(true, dataLakeDTOS, null);
    }


    /**
     * These method is for drop down of data ware house
     *
     * @return
     */
    @Override
    public ResponseDTO getDataWareHouseMasterDropdown() {
        List<DataWarehouseMaster> dataLakeCategoryMasters = dataWarehouseMasterRepository.findAll();
        List<DataLakeMasterDTO> dataLakeDTOS = dataLakeCategoryMasters.stream().map(master -> {
            DataLakeMasterDTO dto = new DataLakeMasterDTO();
            dto.setId(master.getId());
            dto.setName(master.getTitle());
            return dto;
        }).collect(Collectors.toList());
        return new ResponseDTO(true, dataLakeDTOS, null);
    }

    /**
     * These method will check the unique name
     *
     * @param uniqueName
     * @return
     */
    @Override
    public ResponseDTO getUniqueName(String uniqueName) {
        // boolean exists = warehouseIndexSetRepository.findAll().stream().anyMatch(set -> set.getIndicesList().equalsIgnoreCase(uniqueName));
        boolean exists = warehouseIndexSetRepository.findAll().stream()
                .anyMatch(set -> set.getIndicesList().stream()
                        .anyMatch(index -> index.getAlias().equalsIgnoreCase(uniqueName))
                );
        return new ResponseDTO(true, !exists, null);
    }


    /**
     * These method will get all logId
     *
     * @param logIdDropDownDTO
     * @return
     */
    @Override
    public ResponseDTO getAllLogId(LogIdDropDownDTO logIdDropDownDTO) {
        Map<String, Object> finalData = new HashMap<>();
        if (logIdDropDownDTO.getIndexIds() == null || logIdDropDownDTO.getIndexIds().isEmpty()) {
            finalData.put("logids", Collections.emptyList());
            finalData.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, finalData, null);
        }
        List<String> indexPatterns = logIdDropDownDTO.getIndexIds().stream().map(String::toLowerCase).collect(Collectors.toList());
        SearchRequest searchRequest = new SearchRequest(indexPatterns.toArray(new String[0]));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().size(logIdDropDownDTO.getSize()).from(logIdDropDownDTO.getPage() * logIdDropDownDTO.getSize()).fetchSource(true).trackTotalHits(true).query(QueryBuilders.existsQuery("logid"));
        searchRequest.source(searchSourceBuilder);
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            List<String> logIds = Arrays.stream(searchResponse.getHits().getHits()).map(hit -> {
                Map<String, Object> sourceMap = hit.getSourceAsMap();
                return sourceMap.containsKey("logid") ? sourceMap.get("logid").toString() : null;
            }).filter(Objects::nonNull).collect(Collectors.toList());
            long totalHits = searchResponse.getHits().getTotalHits().value;
            finalData.put("logids", logIds);
            finalData.put(Constants.TOTAL_COUNT, totalHits);
        } catch (Exception e) {
            finalData.put("logids", new ArrayList<>());
            finalData.put(Constants.TOTAL_COUNT, 0);
        }
        return new ResponseDTO(true, finalData, null);
    }

    /**
     * These method is mainly use to see the details of log
     *
     * @param indexPattern
     * @param logId
     * @return
     */
    @Override
    public ResponseDTO getLogData(String indexPattern, String logId) {
        try {
            LogDetailDTO logDetail = new LogDetailDTO();
//            WarehouseIndexSet indexSet = warehouseIndexSetRepository.getbyAlias(indexPattern.toLowerCase()).stream().findFirst().orElse(null);
//            Optional<MappingOfIndexEntity> dataLakeIndexData = mappingOfIndexRepository.findAll().stream().filter(mapping -> mapping.getMappingIndexWithConnectionInfo().stream().anyMatch(mappingIndex -> indexPattern.equalsIgnoreCase(mappingIndex.getIndexName()))).findFirst();
//            if (indexSet != null && dataLakeIndexData.isEmpty()) {
//                // case 1: only indexSet is found
//                PipelineEntity pipelineData = pipelineRepository.findByPipelineId(indexSet.getPipelineId());
//                if (pipelineData != null) {
//                    SourceConnector sourceConnector = sourceConnectorRepository.findByConnectionID(pipelineData.getConnectionId());
//                    populateLogDetailWithConnector(logDetail, sourceConnector);
//                }
//            } else if (dataLakeIndexData.isPresent() && indexSet == null) {
//                // case 2: only dataLakeIndexData is found
//                String connectionId = dataLakeIndexData.get().getConnectionId();
//                SourceConnector sourceConnector = sourceConnectorRepository.findByConnectionID(connectionId);
//                populateLogDetailWithConnector(logDetail, sourceConnector);
//            }

            SearchRequest searchRequest = new SearchRequest(indexPattern.toLowerCase());
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().fetchSource(true).query(QueryBuilders.wildcardQuery("logid", "*" + logId+ "*"));
            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            long totalHits = searchResponse.getHits().getTotalHits().value;
            if (totalHits == 1) {
                SearchHit hit = searchResponse.getHits().getAt(0);
                Map<String, Object> sourceData = hit.getSourceAsMap();
                logDetail.setRawMessage((String) sourceData.get("message"));
                sourceData.remove("message");
                logDetail.setExpandedLogs(sourceData);
                return new ResponseDTO(true, logDetail, null);
            } else if (totalHits == 0) {
                return new ResponseDTO(true, new HashMap<>(), null);
            } else {
                throw new CatsCustomException(new IllegalArgumentException("More than one logId found."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "multiple.log.error");
            }
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching index pattern data."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
        }
    }

    private void populateLogDetailWithConnector(LogDetailDTO logDetail, SourceConnector sourceConnector) {
        if (sourceConnector == null) return;
        logDetail.setConnectionId(sourceConnector.getConnectionID());
        logDetail.setConnectionName(sourceConnector.getConnectionName());
        Optional<TenantAdapterEntity> adapterOptional = adapterRepository.findById(sourceConnector.getAdapterId());
        if (adapterOptional.isPresent()) {
            TenantAdapterEntity adapter = adapterOptional.get();
            List<String> protocols = adapter.getProtocols().stream().map(ProtocolEntity::getProtocolName).collect(Collectors.toList());
            List<String> subDomains = adapter.getSubDomains().stream().map(SubDomainEntity::getSubDomainName).collect(Collectors.toList());
            logDetail.setProtocols(protocols);
            logDetail.setSubDomains(subDomains);
            logDetail.setAdapterName(adapter.getAdapterName());
            logDetail.setAdapterIcon(adapter.getIcon());
        }
    }


    /**
     * These method is mainly use to get list of headers of elastic with respect to index
     *
     * @param searchSuggestionDTO
     * @return
     */

    @Override
    public ResponseDTO getHeaderSuggestion(HeaderSuggestionDTO searchSuggestionDTO) {
        if(searchSuggestionDTO.getIndexIds() == null || searchSuggestionDTO.getIndexIds().isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put(Constants.HEADERS, new ArrayList<>());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        }
        List<String> indexPatterns = searchSuggestionDTO.getIndexIds().stream().map(String::toLowerCase).collect(Collectors.toList());

        int from = searchSuggestionDTO.getPage() * searchSuggestionDTO.getSize();
        int to = from + searchSuggestionDTO.getSize();

        GetMappingsRequest getMappingsRequest = new GetMappingsRequest();
        getMappingsRequest.indices(indexPatterns.toArray(new String[0]));

        try {

            GetMappingsResponse getMappingsResponse = restHighLevelClient.indices().getMapping(getMappingsRequest, RequestOptions.DEFAULT);

            Set<String> resultHeaders = new HashSet<>();

            for (String index : getMappingsResponse.mappings().keySet()) {
                MappingMetadata mappingMetadata = getMappingsResponse.mappings().get(index);
                Map<String, Object> sourceAsMap = mappingMetadata.getSourceAsMap();
                Map<String, Object> properties = (Map<String, Object>) sourceAsMap.get(Constants.PROPERTIES);
                if (properties != null) {
                    extractFieldNames(properties, resultHeaders, null);
                }
            }
            String headerName = searchSuggestionDTO.getHeaderName();
            if (headerName != null && !headerName.isEmpty()) {
                resultHeaders = resultHeaders.stream().filter(s -> s != null && s.toLowerCase().contains(headerName.toLowerCase())).collect(Collectors.toSet());
            }

            List<String> fieldNamesList = new ArrayList<>(resultHeaders);
            fieldNamesList.sort(String::compareTo);

            int listSize = fieldNamesList.size();

            if (from >= listSize) {
                return new ResponseDTO(true, new ArrayList<>(), null);
            }

            List<String> suggestionResponse;
            if (from < listSize && to >= listSize) {
                suggestionResponse = fieldNamesList.subList(from, listSize);
            } else {
                suggestionResponse = fieldNamesList.subList(from, to);
            }
            Map<String, Object> finalResponse = new HashMap<>();
            finalResponse.put(Constants.HEADERS, suggestionResponse);
            finalResponse.put(Constants.TOTAL_COUNT, fieldNamesList.size());
            return new ResponseDTO(true, finalResponse, null);

        } catch (Exception e) {
            Map<String, Object> finalResponse = new HashMap<>();
            finalResponse.put(Constants.HEADERS, new ArrayList<>());
            finalResponse.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, finalResponse, null);            }
    }

    private void extractFieldNames(Map<String, Object> properties, Set<String> resultHeaders, String parentPath) {
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            String fieldName = entry.getKey();
            String fullPath = (parentPath == null) ? fieldName : parentPath + "." + fieldName;

            resultHeaders.add(fullPath);

            Object fieldProps = entry.getValue();
            if (fieldProps instanceof Map) {
                Map<String, Object> fieldPropsMap = (Map<String, Object>) fieldProps;

                if (fieldPropsMap.containsKey("properties")) {
                    Map<String, Object> nestedProperties = (Map<String, Object>) fieldPropsMap.get("properties");
                    extractFieldNames(nestedProperties, resultHeaders, fullPath);
                }
            }
        }
    }

    /**
     * These method is mainly use to get list of headers data of elastic with respect to index and header
     */
    @Override
    public ResponseDTO getDataSuggestion(DataSuggetionDTO fieldValueSuggestionDTO) {
        List<String> indexPatterns = fieldValueSuggestionDTO.getIndexIds().stream().map(String::toLowerCase).collect(Collectors.toList());

        String fieldName = fieldValueSuggestionDTO.getHeaderName();
        String value = fieldValueSuggestionDTO.getValue();
        int from = fieldValueSuggestionDTO.getPage() * fieldValueSuggestionDTO.getSize();
        int to = from + fieldValueSuggestionDTO.getSize();

        SearchRequest searchRequest = new SearchRequest(indexPatterns.toArray(new String[0]));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();


        if (value != null && !value.isEmpty()) {
            String wildcardOriginal = "*" + value + "*";
            String wildcardLower = "*" + value.toLowerCase() + "*";

            boolQuery.should(
                    QueryBuilders.wildcardQuery(fieldName, wildcardOriginal)
            );

            boolQuery.should(
                    QueryBuilders.wildcardQuery(fieldName, wildcardLower)
            );

            boolQuery.should(
                    QueryBuilders.wildcardQuery(fieldName.toLowerCase(), wildcardOriginal)
            );

            boolQuery.should(
                    QueryBuilders.wildcardQuery(fieldName.toLowerCase(), wildcardLower)
            );

            boolQuery.minimumShouldMatch(1);
            searchSourceBuilder.query(boolQuery);

        } else {
            searchSourceBuilder.query(QueryBuilders.existsQuery(fieldName));
        }

        searchSourceBuilder.from(from);
        searchSourceBuilder.size(to);
        searchRequest.source(searchSourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            Set<String> resultValues = new HashSet<>();
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                Object fieldValue = hit.getSourceAsMap().get(fieldName);
                if (fieldValue != null) {
                    resultValues.add(fieldValue.toString());
                }
            }

            List<String> fieldValuesList = new ArrayList<>(resultValues);
            fieldValuesList.sort(String::compareTo);

            Map<String, Object> finalResponse = new HashMap<>();
            finalResponse.put(Constants.HEADERS_VALUES, fieldValuesList);
            finalResponse.put(Constants.TOTAL_COUNT, fieldValuesList.size());
            return new ResponseDTO(true, finalResponse, null);
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching field values."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
        }
    }


    /**
     * These method is mainly use to give count and volume of similar msg
     *
     * @param countAndVolumeDTO
     * @return
     */
    @Override
    public ResponseDTO getCountAndVolume(CountAndVolumeDTO countAndVolumeDTO) {
        try {
            List<String> indexPatterns = countAndVolumeDTO.getIndexIds().stream().map(String::toLowerCase).collect(Collectors.toList());
            if(indexPatterns==null||indexPatterns.isEmpty()){
                Map<String,Object> response=new HashMap<>();
                response.put("group-data",List.of());
                response.put("afterKey",null);
                response.put("count",0);
                return new ResponseDTO(true,response,null);
            }

            List<String> headers = countAndVolumeDTO.getHeaderName();

            long startTimeInSeconds = countAndVolumeDTO.getStartTime();
            long endTimeInSeconds = countAndVolumeDTO.getEndTime();
            long timeInterval = calculateTimeInterval(startTimeInSeconds, endTimeInSeconds);

            String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(startTimeInSeconds);
            String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(endTimeInSeconds);

            // int from = countAndVolumeDTO.getPage() * countAndVolumeDTO.getSize();
            Map<String, Object> afterKey = countAndVolumeDTO.getAfterKey();
            BoolQueryBuilder query = buildElasticsearchQuery(startTime, endTime);
            CompositeAggregationBuilder aggregation = buildAggregation(headers, countAndVolumeDTO.getSize(),afterKey);

            SearchRequest searchRequest = new SearchRequest(indexPatterns.toArray(new String[0]));
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(query).aggregation(aggregation).size(countAndVolumeDTO.getSize()).trackTotalHits(true);

            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            long totalDocCount = getTotalDocumentCount(indexPatterns);
            Map<String, Object> resultData = processSearchResponse(searchResponse, headers, timeInterval, totalDocCount, startTime, endTime);

            return new ResponseDTO(true, resultData, null);
        } catch (IOException e) {
            LOG.error("Error occurred while fetching index pattern data: {}", e.getMessage(), e);
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching index pattern data."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
        }
    }

    private long calculateTimeInterval(long startTimeInSeconds, long endTimeInSeconds) {
        return Math.max((endTimeInSeconds - startTimeInSeconds) / 10, 1);
    }

    private BoolQueryBuilder buildElasticsearchQuery(String startTime, String endTime) {
        return QueryBuilders.boolQuery().filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime));
    }

    private CompositeAggregationBuilder buildAggregation(List<String> headers, int size, Map<String, Object> afterKey) {
        List<CompositeValuesSourceBuilder<?>> sources = headers.stream().map(header -> new TermsValuesSourceBuilder(header).field(header)).collect(Collectors.toList());
        CompositeAggregationBuilder aggregation = AggregationBuilders.composite("group_by_headers", sources).size(size);
        if (afterKey != null && !afterKey.isEmpty()) {
            aggregation.aggregateAfter(afterKey);
        }
        return aggregation;
    }

    private long getTotalDocumentCount(List<String> indexPatterns) throws IOException {
        CountRequest countRequest = new CountRequest(indexPatterns.toArray(new String[0]));
        countRequest.query(QueryBuilders.matchAllQuery());
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        return countResponse.getCount();
    }

    private Map<String, Object> processSearchResponse(SearchResponse searchResponse, List<String> headers, long timeInterval, long totalDocCount, String startTime, String endTime) throws IOException {
        Map<String, Object> resultData = new HashMap<>();
        ParsedComposite aggregation = searchResponse.getAggregations().get("group_by_headers");
        List<Map<String, Object>> recordsList = new ArrayList<>();
        Map<String, Object> afterKey = null;
        long groupedCount = aggregation.getBuckets().size();
        for (ParsedComposite.ParsedBucket bucket : aggregation.getBuckets()) {
            Map<String, Object> keyMap = bucket.getKey();
            long count = bucket.getDocCount();

            double volume = Math.max((double) count / timeInterval, 1);

            Map<String, Object> headerData = new HashMap<>();
            for (String header : headers) {
                headerData.put(header, keyMap.get(header));
            }
            String cluster = headerData.entrySet().stream().map(entry -> entry.getKey() + ":" + entry.getValue()).collect(Collectors.joining("||"));

            Map<String, Object> logDetails = fetchLogDetails(keyMap, startTime, endTime);
            Map<String, Object> recordData = new HashMap<>();
            recordData.put("headers", headerData);
            recordData.put("groupCount", count);
            recordData.put("volume", volume);
            recordData.put("cluster", cluster);
            recordData.put("indexSize", totalDocCount);
            //recordData.put("logId", logDetails.get("logId"));
            recordData.put("timestampCount", logDetails.get("timestampCount"));

            recordsList.add(recordData);
            afterKey = bucket.getKey();
        }
        resultData.put("group-data", recordsList);
        resultData.put("afterKey", afterKey);
        long totalRecords = searchResponse.getHits().getTotalHits().value;
        resultData.put(Constants.TOTAL_COUNT, totalRecords);

        return resultData;
    }

    private Map<String, Object> fetchLogDetails(Map<String, Object> keyMap, String startTime, String endTime) throws IOException {
        Set<String> logIds = new HashSet<>();
        Map<String, Integer> timestampFrequencyMap = new HashMap<>();

        SearchRequest logSearchRequest = new SearchRequest();
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        for (Map.Entry<String, Object> entry : keyMap.entrySet()) {
            queryBuilder.must(QueryBuilders.termQuery(entry.getKey() , entry.getValue()));
//            queryBuilder.must(QueryBuilders.termQuery(entry.getKey() + ".keyword", entry.getValue()));
        }

        queryBuilder.must(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime));

        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.fetchSource(new String[]{"logid", "timestamp"}, null);
        logSearchRequest.source(searchSourceBuilder);
        SearchResponse logSearchResponse = restHighLevelClient.search(logSearchRequest, RequestOptions.DEFAULT);

        for (SearchHit hit : logSearchResponse.getHits().getHits()) {
            Map<String, Object> source = hit.getSourceAsMap();
            Object logId = source.get("logid");
            Object timestamp = source.get("timestamp");

            if (logId != null) {
                logIds.add(logId.toString());
            }
            if (timestamp != null) {
                String timestampStr = timestamp.toString();
                timestampFrequencyMap.put(timestampStr, timestampFrequencyMap.getOrDefault(timestampStr, 0) + 1);
            }
        }

        Map<String, Object> logDetails = new HashMap<>();
        //   logDetails.put("logId", logIds);
        logDetails.put("timestampCount", timestampFrequencyMap);

        return logDetails;
    }

    @Override
    public ResponseDTO getAllLogsData(List<String> logs, int pageNumber, int pageSize, String searchMessage, String startDate, String endDate) {
        try {
            SearchRequest searchRequest = new SearchRequest("*");
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            if (logs != null && !logs.isEmpty()) {
//                boolQuery.must(QueryBuilders.termsQuery("logid.keyword", logs));
                boolQuery.must(QueryBuilders.termsQuery("logid", logs));
            }
            if (searchMessage != null && !searchMessage.trim().isEmpty()) {
                boolQuery.must(QueryBuilders.wildcardQuery("message", "*" + searchMessage + "*"));
            }
            String formattedStart = LocalDateAndTimeUtils.locatDateAndTime_6(Long.parseLong(startDate));
            String formattedEnd = LocalDateAndTimeUtils.locatDateAndTime_6(Long.parseLong(endDate));
            boolQuery.filter(QueryBuilders.rangeQuery("timestamp").gte(formattedStart).lte(formattedEnd));
            sourceBuilder.query(boolQuery);
            sourceBuilder.from(pageNumber * pageSize);
            sourceBuilder.size(pageSize);
            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            long totalRecords = response.getHits().getTotalHits().value;
            List<Map<String, Object>> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                results.add(hit.getSourceAsMap());
            }
            Map<String, Object> finalResults = new HashMap<>();
            finalResults.put("log_id_info", results);
            finalResults.put(Constants.TOTAL_COUNT, totalRecords);
            return new ResponseDTO(true, finalResults, null);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching log id data."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elastic.log.search.error");
        }
    }

    @Override
    public HeaderDTO getHeaderByModuleNameAndTableName(String moduleName, String tableName) {
        HeaderEntity header = headerRepository.findByModuleNameAndTableNameAllIgnoreCase(moduleName, tableName).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.Header_IS_NULL), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
        return mapper.map(header, HeaderDTO.class);
    }


    @Override
    public ResponseDTO getLogsDataOfCountAndVolume(Map<String, Object> headerData, List<String> indexIds, int pageNumber, int pageSize, String searchMessage, String startDate, String endDate) {
        try {
            List<String> indexPatterns = indexIds.stream().map(String::toLowerCase).toList();
            SearchRequest searchRequest = new SearchRequest(indexPatterns.toArray(new String[0]));
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            for (Map.Entry<String, Object> entry : headerData.entrySet()) {
//                boolQuery.must(QueryBuilders.termQuery(entry.getKey() + ".keyword", entry.getValue()));
                boolQuery.must(QueryBuilders.termQuery(entry.getKey() , entry.getValue()));
            }
            String formattedStart = LocalDateAndTimeUtils.locatDateAndTime_7(Long.parseLong(startDate));
            String formattedEnd = LocalDateAndTimeUtils.locatDateAndTime_7(Long.parseLong(endDate));
            boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(formattedStart).to(formattedEnd).includeLower(true).includeUpper(true));
            if (searchMessage != null && !searchMessage.trim().isEmpty()) {
                boolQuery.must(QueryBuilders.wildcardQuery("message", "*" + searchMessage + "*"));
            }
            sourceBuilder.query(boolQuery);
            sourceBuilder.from(pageNumber * pageSize);
            sourceBuilder.size(pageSize);
            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            long totalRecords = response.getHits().getTotalHits().value;
            List<Map<String, Object>> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                results.add(hit.getSourceAsMap());
            }
            Map<String, Object> finalResults = new HashMap<>();
            finalResults.put("log_id_info", results);
            finalResults.put(Constants.TOTAL_COUNT, totalRecords);
            return new ResponseDTO(true, finalResults, null);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching log id data."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elastic.log.search.error");
        }
    }


    @Override
    public ResponseDTO searchWithSearchAfterKey(ElasticSearchDTO elasticSearchDTO, String afterKey) {
        AfterKeySearchResponseDTO searchWithSearchAfter = elasticSearchService.searchWithSearchAfter(elasticSearchDTO, afterKey);
        List<Map<String, Object>> response = new ArrayList<>();
        SearchHit[] hits = searchWithSearchAfter.getSearchResponse().getHits().getHits();
        for (SearchHit searchHit : hits) {
            response.add(searchHit.getSourceAsMap());
        }
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO searchAllData(ElasticSearchDTO elasticSearchDTO) {
        SearchResponse searchData = elasticSearchService.searchAllData(elasticSearchDTO);
        List<Map<String, Object>> response = new ArrayList<>();
        SearchHit[] hits = searchData.getHits().getHits();
        for (SearchHit searchHit : hits) {
            response.add(searchHit.getSourceAsMap());
        }
        return new ResponseDTO(true, response, null);
    }

    @Override
    public Boolean compareJsonWithString(Map<String,Object> docMap, String queryInString){
        return elasticSearchService.compareJsonWithString(docMap,queryInString);
    }

}
