package com.in2it.cats.workstation.serviceImpl;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.in2it.cats.workstation.entity.*;
import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.repository.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.support.WriteRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.index.query.TermsQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.global.ParsedGlobal;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.ParsedCardinality;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.cats.acl.token.client.util.JwtUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.enums.AlertStatusEnum;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.feign.ITSMFeign;
import com.in2it.cats.workstation.service.AlertKpiService;
import com.in2it.cats.workstation.service.AlertService;

import jakarta.servlet.http.HttpServletRequest;


@Service
public class AlertServiceImpl implements AlertService {

    private static final Logger LOG = LogManager.getLogger(AlertServiceImpl.class);
    @Autowired
    EventClassificationRepository eventClassificationRepository;
    @Autowired
    AlertDefinitionRepository alertDefinitionRepository;
    @Autowired
    private ResolutionCategoryMasterRepository resolutionCategoryMasterRepository;
    @Autowired
    private AlertStatusRepository alertStatusRepository;
    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private JwtUtils jwtUtil;

    @Autowired
    private ITSMFeign itsmFeign;

    @Value("${itsm.authorization}")
    private String authorization;

    @Autowired
    private AlertTagRepository alertTagRepository;
    
    @Autowired
    private AlertCustomViewRepository alertCustomViewRepository;

    @Autowired
    private AlertKpiService alertKpiService;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private WidgetRepository widgetRepository;
    @Autowired
    private RunbookInstanceRepository runbookInstanceRepository;

    @Autowired
    private IntegrationRepository integrationRepository;

    public static String getTimeAgo(LocalDateTime dateTime, ZoneId zone) {
        LocalDateTime now = LocalDateTime.now(zone);

        // First calculate the date-based difference
        Period period = Period.between(dateTime.toLocalDate(), now.toLocalDate());
        long years = period.getYears();
        long months = period.getMonths();
        long days = period.getDays();

        // Now calculate the time-based difference
        LocalTime startTime = dateTime.toLocalTime();
        LocalTime endTime = now.toLocalTime();

        Duration duration = Duration.between(startTime, endTime);
        if (duration.isNegative()) {
            duration = duration.plusDays(1);
            days -= 1;
        }

        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;

        // final response
        StringBuilder sb = new StringBuilder();
        if (years > 0) sb.append(years).append(" year").append(years > 1 ? "s" : "").append(" ");
        if (months > 0) sb.append(months).append(" month").append(months > 1 ? "s" : "").append(" ");
        if (days > 0) sb.append(days).append(" day").append(days > 1 ? "s" : "").append(" ");
        if (hours > 0) sb.append(hours).append(" hour").append(hours > 1 ? "s" : "").append(" ");
        if (minutes > 0) sb.append(minutes).append(" minute").append(minutes > 1 ? "s" : "").append(" ");

        String result = sb.toString().trim();
        return result.isEmpty() ? "Just now" : result + " ago";
    }

    @Override
    public ResponseDTO getAllResolutionCategory() {
        List<String> resolutionCategory = resolutionCategoryMasterRepository.findAll().stream().map(ResolutionCategoryMasterEntity::getName).toList();
        return new ResponseDTO(true, Map.of(Constants.RESOLUTION_CATEGORY, resolutionCategory), null);
    }

    @Override
    public ResponseDTO getAlertStatus() {
        List<String> alertStatusMaster = alertStatusRepository.findAll().stream().map(AlertStatusMaster::getAlertName).toList();
        return new ResponseDTO(true, Map.of("status", alertStatusMaster), null);
    }

    @Override
    public ResponseDTO updateAlertStatus(String alertId, String status) {
        try {
            String token = httpServletRequest.getHeader("Authorization");
            String decryptToken = jwtUtil.getDecryptedToken(token);
            String owner = jwtUtil.getUserNameFromJwtToken(decryptToken);
            SearchRequest searchRequest = new SearchRequest(Constants.ALERT_SCHEMA_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            TermsQueryBuilder termsQuery = QueryBuilders.termsQuery("alertId", alertId);
            searchRequest.source(sourceBuilder.query(termsQuery));
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> message = hit.getSourceAsMap();
                if(message.get(Constants.ALERT_STATUS)==null){
                    message.put(Constants.ALERT_STATUS,AlertStatusEnum.NEW.getValue());
                }
                if (AlertStatusEnum.fromValue(status).ordinal() >= AlertStatusEnum.fromValue((String) message.get(Constants.ALERT_STATUS)).ordinal()) {
                    Map<String, Object> updateMap = new HashMap<>();
                    updateMap.put(Constants.ALERT_STATUS, status);
                    updateMap.put("owner", owner);
                    UpdateRequest updateRequest = new UpdateRequest(hit.getIndex(), hit.getId())
                            .doc(updateMap);
                    restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
                } else {

                    throw new CatsCustomException(new RuntimeException("something went wrong in alert status"), HttpStatus.NOT_FOUND.toString(), "missing.request.body.msg.invaliddata");
                }

            }


        } catch (IOException e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
        }
        return new ResponseDTO(true, Map.of("message", "Successfully update alert status"), null);
    }
 
    @Override
    public ResponseDTO resolveCategoryStatus(ResolveCategoryDTO resolveCategoryDTO) {
        try {
            SearchRequest searchRequest = new SearchRequest(Constants.ALERT_SCHEMA_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            TermsQueryBuilder termsQuery = QueryBuilders.termsQuery("alertId", resolveCategoryDTO.getAlertId());
            searchRequest.source(sourceBuilder.query(termsQuery));
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> message = hit.getSourceAsMap();
                Map<String, Object> updateMap = new HashMap<>();
                updateMap.put("resolutionCategory", resolveCategoryDTO.getResolutionCategory());
                updateMap.put("reason", resolveCategoryDTO.getReason());

                UpdateRequest updateRequest = new UpdateRequest(hit.getIndex(), hit.getId())
                        .doc(updateMap);
                UpdateResponse updateResponse = restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
                if (!message.get(Constants.ALERT_STATUS).equals("Resolved") && updateResponse.getResult() == DocWriteResponse.Result.UPDATED) {
                    updateAlertStatus(resolveCategoryDTO.getAlertId(), "Resolved");
                }
            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
        }

        return new ResponseDTO(true, Map.of("message", "Successfully Resolved "), null);
    }

    @Override
    public Map<String, Object> getAlertData(String room, AlertRequestDTO alertRequestDTO) {
        LOG.info("Alert method call");
        Map<String, Object> response = new HashMap<>();
        response.put("total_count", 0);
//        response.put("rows", List.of());
        long before = alertRequestDTO.getEndTime() - alertRequestDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
        LOG.info("FE passed time for event live data for alerts {} {} {}", alertRequestDTO.getStartTime(),
                alertRequestDTO.getEndTime(), starTime);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));

        //global filter query
        if (alertRequestDTO.getFilterInfo() != null && !alertRequestDTO.getFilterInfo().isEmpty()) {
            for (Map.Entry<String, Set<String>> headerEntry : alertRequestDTO.getFilterInfo().entrySet()) {
                String headerName = headerEntry.getKey();
                Set<String> headerValues = headerEntry.getValue();
                if (headerValues != null && !headerValues.isEmpty()) {
                    TermsQueryBuilder headerTermsQuery = QueryBuilders.termsQuery(headerName, headerValues);
                    boolQuery.must(headerTermsQuery);
                }
            }
        }

        SearchRequest searchRequest = new SearchRequest(Constants.SOCKET_ALERT_INDEX);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(500);
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.sort("timestamp", SortOrder.DESC);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            LOG.error("exception occurred while connecting with elastic for alert query {}",e);
        }
        SearchHits searchHits = searchResponse.getHits();
        Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
        if (!extractedResponse.isEmpty()) {
//            response.put("rows", extractedResponse.get("rows"));
            response.put("total_count", searchHits.getTotalHits().value);

            List<Map<String,Object>> kpiGraphList=new ArrayList<>();
            //mapping operational graph data
            Map<String,Object> operationalEfficiencyKpis=alertKpiService.getOperationalEfficiencyKpis(alertRequestDTO.getStartTime(),alertRequestDTO.getEndTime());
            kpiGraphList.add(operationalEfficiencyKpis);

            //mapping alert quality and accuracy graph data
            Map<String,Object> accuracyGraph=alertKpiService.getAlertQualityAndAccuracyKpis(alertRequestDTO.getStartTime(),alertRequestDTO.getEndTime());
            kpiGraphList.add(accuracyGraph);

            List<Map<String,Object>> volumeGraphList=new ArrayList<>();
            //mapping alertVolumeGraph
            AlertVolumeGraphReqDTO alertVolumeGraphReqDTO=new AlertVolumeGraphReqDTO();
            alertVolumeGraphReqDTO.setEndTime(alertRequestDTO.getEndTime());
            alertVolumeGraphReqDTO.setStartTime(alertRequestDTO.getStartTime());
            Map<String,Object> volumeGraph =getAlertVolumeGraph(alertVolumeGraphReqDTO);
            volumeGraphList.add(volumeGraph);

            response.put("kpiGraph",kpiGraphList);
            response.put("volumeGraph",volumeGraphList);
        }
        //socketComponent.sendMessage(room, "get_alert_message",response);
        return response;
    }

    public Map<String, List<Map<String, Object>>> extractDataFromSearchResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = extractUserResponse(searchResponse);
        return indexDocumentsResponse;
    }

    private Map<String, List<Map<String, Object>>> extractUserResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = new HashMap<>();
        SearchHit[] searchHitsArray = searchResponse.getHits().getHits();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
        List<Map<String, Object>> docList = new ArrayList<>();
        for (SearchHit hit : searchHitsArray) {
            Map<String, Object> hitMap = hit.getSourceAsMap();
            HashMap<String, Object> docMap = new HashMap<>();
            String indexName = hitMap.get("schemaName").toString();
            docMap.put("schemaName", indexName);
            String timestamp = hitMap.get("timestamp").toString();
            if (!timestamp.endsWith("Z")) {
                timestamp = timestamp + "Z";
            }
            Instant instant = Instant.parse(timestamp);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));

            docMap.put("createdDate", dateTime.format(formatter));
            docMap.put("id", hitMap.get("id"));
            docMap.put("alertId", hitMap.get("alertId"));
            docMap.put("severity", hitMap.get("severity"));
            docMap.put("alertStatus", hitMap.get("alertStatus")!=null?hitMap.get("alertStatus"):"New");
            docMap.put("alertTitle", hitMap.get("alertName"));
            docMap.put("alertAction", "Ticket");// as per the current scenario we support only Ticket that,s why it is hardcoded.
            docMap.put("eventClassificationName", hitMap.get(Constants.EVENT_ID));
            docMap.put("tag", hitMap.get("alertTags")!=null?hitMap.get("alertTags"):Arrays.asList());
            docMap.put("owner", hitMap.containsKey("owner") ? hitMap.get("owner") : "Unassigned");
            docMap.put("dataPipelineId", hitMap.get("pipelineId"));
            //alert age
            docMap.put("alertAge", getTimeAgo(dateTime, ZoneId.of("UTC")));
            docMap.put("ticketId",hitMap.get("ticketId"));
            docList.add(docMap);
        }
        indexDocumentsResponse.put("rows", docList);
        return indexDocumentsResponse;
    }

    @Override
    public ResponseDTO getAlertDetails(String alertId) {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        TermQueryBuilder termQuery = QueryBuilders.termQuery(Constants.ALERT_ID, alertId);
        searchSourceBuilder.query(termQuery);

        searchRequest.source(searchSourceBuilder);
        AlertDetailsResponseDTO alertDetailsResponseDTO = new AlertDetailsResponseDTO();
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            prepareAlertDetailsResponse(searchResponse, alertDetailsResponseDTO);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return new ResponseDTO(true, alertDetailsResponseDTO, null);
    }

    @SuppressWarnings("unchecked")
	private AlertDetailsResponseDTO prepareAlertDetailsResponse(SearchResponse searchResponse, AlertDetailsResponseDTO alertDetailsResponseDTO) {
        Map<String, Object> alertSource = searchResponse.getHits().getHits()[0].getSourceAsMap();

        String id = (String) alertSource.get("oid");
//            throw new CatsCustomException(new IllegalArgumentException("oid is not present"), HttpStatus.BAD_REQUEST.toString(), "missing.request.body.msg.invaliddata");
        String timestamp =alertSource.get("timestamp")!=null?(String) alertSource.get("timestamp"):"";
        
        Instant instant = Instant.parse(timestamp);
        LocalDateTime utc = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        String timeAgo = AlertServiceImpl.getTimeAgo(utc, ZoneId.of("UTC"));
        
        String formatedTime = LocalDateAndTimeUtils.localDateAndTime_9(timestamp);

        AlertDefinitionEntity alertDefinitionEntity = alertDefinitionRepository.findByAlertName((String) alertSource.get("alertName")).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Alert name must be unique and valid"), HttpStatus.BAD_REQUEST.toString(), "missing.request.body.msg.invaliddata"));
        String waitTimeWithUnit = "";
        if(alertDefinitionEntity.getAlertActions() != null && !alertDefinitionEntity.getAlertActions().isEmpty()){
            Long waitTime = alertDefinitionEntity.getAlertActions().stream().findFirst().get().getWaitTime();
            String timeUnit = alertDefinitionEntity.getAlertActions().stream().findFirst().get().getTimeUnit();
            waitTimeWithUnit= waitTime + " " + timeUnit;
        }

        AlertDetailsResponseDTO.AlertInformation alertInformation = new AlertDetailsResponseDTO.AlertInformation();
        AlertDetailsResponseDTO.AlertClearanceCondition alertClearanceCondition = new AlertDetailsResponseDTO.AlertClearanceCondition();
        AlertDetailsResponseDTO.Assigned assigned = new AlertDetailsResponseDTO.Assigned();
        AlertDetailsResponseDTO.TriggerCondition triggerCondition = new AlertDetailsResponseDTO.TriggerCondition();
        if (id == null){
            alertInformation.setEventClassificationName("");
            alertClearanceCondition.setConditions(alertDefinitionEntity.getAlertClearLogic().getQuery());
            triggerCondition.setConditions(alertDefinitionEntity.getRuleLogic().getRuleQuery());
            triggerCondition.setDataWarehouse("");
            triggerCondition.setSchema(alertDefinitionEntity.getSchemaName());
            triggerCondition.setEventClassification("");
        }else{
            eventClassificationRepository.findById(id).ifPresent(eventClassificationEntity -> {
                alertInformation.setEventClassificationName(eventClassificationEntity.getEventClassificationName());
                alertClearanceCondition.setConditions(eventClassificationEntity.getEventClearCondition().getQuery());
                triggerCondition.setConditions(eventClassificationEntity.getBuilderMode().getQuery());
                triggerCondition.setDataWarehouse(eventClassificationEntity.getSchemaName().stream().filter(schema -> schema.isFlag()).findFirst().get().getIndexName());
                triggerCondition.setSchema(eventClassificationEntity.getSchemaName().stream().filter(schema -> schema.isFlag()).findFirst().get().getSchema());
                triggerCondition.setEventClassification(eventClassificationEntity.getEventClassificationId());
            });
        }

        triggerCondition.setAlertWaitTime(waitTimeWithUnit);
        assigned.setName("");
        assigned.setStatus("");
        assigned.setPicture("");
        alertClearanceCondition.setAutomationSuccess("");
        alertInformation.setAlertAction("");
        alertInformation.setAssigneeGroup("");
        alertInformation.setDueDate("");
        alertInformation.setOwner(alertSource.get("owner") != null ? (String)alertSource.get("owner"):"");
        alertInformation.setAutomationSuccess("");
        alertInformation.setResolutionCategory(alertSource.get("resolutionCategory") != null ? (String)alertSource.get("resolutionCategory"):"");
        alertInformation.setReason(alertSource.get("reason") != null ? (String)alertSource.get("reason"):"");
        alertDetailsResponseDTO.setAlertInformation(alertInformation);
        alertDetailsResponseDTO.setAlertClearanceConditions(alertClearanceCondition);
        alertDetailsResponseDTO.setAssigned(assigned);
        alertDetailsResponseDTO.setTriggerConditions(triggerCondition);
        alertDetailsResponseDTO.setTicketId(alertSource.get("ticketId") != null ? (String) alertSource.get("ticketId"):"");

        alertInformation.setEventsCount("");
        alertInformation.setCreatedDate(formatedTime);
        alertInformation.setTimeAgo(timeAgo);
        alertInformation.setTags(alertSource.get("alertTags")!=null?(List<String>)alertSource.get("alertTags"):null);



        return alertDetailsResponseDTO;
    }

    public ResponseDTO createWorkLog(WorkLogDTO ticketLogDTO) {
        Map<String, Object> userInfo = userInfo();
        if (ticketLogDTO.getTicketId() != null) {

            try {
                float version=1.0f;
                Map<String,Object> jsonData=new HashMap<>();
                jsonData.put("operation","core/update");
                jsonData.put("comment","Synchronization from blah...");
                jsonData.put("class","Incident");
                jsonData.put("key",getTicketIdKey(ticketLogDTO.getTicketId()));
                jsonData.put("output_fields","*");

                Map<String,Object> fields=new HashMap<>();
                fields.put("public_log",ticketLogDTO.getWorklogEntry());

                jsonData.put("fields",fields);

                ObjectMapper mapper = new ObjectMapper();
                String jsonData1 = mapper.writeValueAsString(jsonData);
                itsmFeign.createWorkLogEntry(version,jsonData1,authorization);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            userInfo.put("worklogEntry", ticketLogDTO.getWorklogEntry());
            userInfo.put("access", "public");
            updateAlertInfo(ticketLogDTO.getId(), userInfo);
        }
        return new ResponseDTO(true, "WorklogEntry created successfully", null);
    }
    private long getTicketIdKey(String ticketId) {

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        TermQueryBuilder termQuery =
                QueryBuilders.termQuery(Constants.TICKET_ID, ticketId);

        searchSourceBuilder.query(termQuery);
        searchSourceBuilder.size(1);
        searchRequest.source(searchSourceBuilder);

        try {
            SearchResponse searchResponse =
                    restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            SearchHit[] hits = searchResponse.getHits().getHits();

            if (hits == null || hits.length == 0) {
                throw new CatsCustomException(new Exception("something went wrong in alert"), HttpStatus.NOT_FOUND.toString(), "data.not.found");

            }

            Map<String, Object> sourceMap = hits[0].getSourceAsMap();

            Object ticketIdKeyObj = sourceMap.get(Constants.TICKET_ID_KEY);

            if (ticketIdKeyObj == null) {
                throw new CatsCustomException(new Exception("something went wrong in alert"), HttpStatus.NOT_FOUND.toString(), "Unable to fetch log entry");

            }

            return Long.parseLong(ticketIdKeyObj.toString());

        } catch (Exception e) {
            throw new CatsCustomException(
                    e,
                    HttpStatus.BAD_REQUEST.toString(),
                    "worklog.entry.error"
            );
        }
    }

    private Map<String, Object> userInfo() {
        String token = httpServletRequest.getHeader("Authorization");
        String decryptToken = jwtUtil.getDecryptedToken(token);
        Map<String, Object> workLogInfo = new HashMap<>();
        workLogInfo.put("userName", jwtUtil.getUserNameFromJwtToken(decryptToken));

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = now.format(formatter);
        workLogInfo.put("dateTime", formattedDateTime);
        return workLogInfo;
    }

    private void updateAlertInfo(String id, Map<String, Object> workLogEntry) {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        TermQueryBuilder termQuery = QueryBuilders.termQuery(Constants.ID, id);
        searchSourceBuilder.query(termQuery);
        searchRequest.source(searchSourceBuilder);
        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] hits = searchResponse.getHits().getHits();
            SearchHit hit = hits[0];
            String docId = hit.getId();
            String realIndex = hit.getIndex();
            Map<String, Object> sourceAsMap = hit.getSourceAsMap();
            List<Map<String, Object>> existingList = (List<Map<String, Object>>) sourceAsMap.getOrDefault("worklog", new ArrayList<>());
            Set<Map<String, Object>> updatedSet = new LinkedHashSet<>(existingList);
            updatedSet.add(workLogEntry);
            Map<String, Object> updateDoc = new HashMap<>();
            updateDoc.put("worklog", new ArrayList<>(updatedSet));
            UpdateRequest updateRequest = new UpdateRequest(realIndex, docId).doc(updateDoc, XContentType.JSON).docAsUpsert(true).setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
            restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }




    @Override
    public ResponseDTO getWorkflowLogEntry(String id, String ticketId) {
        Map<String,List<Map<String,Object>>> workflowLogs=new HashMap<>();
        if(ticketId!=null&&!ticketId.isEmpty()){
         return  getPublicAndPrivateWorklog(ticketId);
//            try{
//                float version=1.0f;
//                Map<String,Object> logInfo=new HashMap<>();
//                logInfo.put("operation","core/get");
//                logInfo.put("class","Incident");
//                logInfo.put("output_fields","*");
//                String[] arr=ticketId.split("-");
//                logInfo.put("key",Integer.valueOf(arr[1]));
//                ObjectMapper mapper = new ObjectMapper();
//                String jsonData1 = mapper.writeValueAsString(logInfo);
//                Map<String,Object> itsmResp=itsmFeign.getWorkLogEntry(version,jsonData1,authorization);
//                Map<String,Object>  flattenMap= flattenJson(itsmResp);
//                ObjectMapper objectMapper=new ObjectMapper();
//               if(flattenMap!=null&&!flattenMap.isEmpty()){
//
//                   for(Map.Entry<String, Object> entry:flattenMap.entrySet()){
//                       Map<String,List<Map<String,Object>>> entriesData =objectMapper.convertValue(entry.getValue(),Map.class);
//                       if(!entriesData.isEmpty()){
//                           List<Map<String, Object>> logsList=entriesData.get("entries").stream().map(e->{
//                               HashMap<String,Object> userInfoMap=new HashMap<>();
//                               userInfoMap.put("userName",e.get("user_login"));
//                               userInfoMap.put("dateTime",e.get("date"));
//                               userInfoMap.put("worklogEntry",e.get("message"));
//
//                           return userInfoMap;}).collect(Collectors.toList());
//
//                           if(entry.getKey().equals("public_log")){
//                              workflowLogs.put("public",logsList);
//                           }
//                           if(entry.getKey().equals("private_log")) {
//                               workflowLogs.put("private",logsList);
//                           }
//                           }
//                   }
//               }
//            } catch (Exception e) {
//                throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "worklog.entry.error");
//            }
        }else{
            SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            TermQueryBuilder termQuery = QueryBuilders.termQuery(Constants.ID, id);
            searchSourceBuilder.query(termQuery);

            searchRequest.source(searchSourceBuilder);
            try {
                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                SearchHit[] hits = searchResponse.getHits().getHits();

                String docId = hits[0].getId();
                Map<String, Object> sourceAsMap = hits[0].getSourceAsMap();
                List<Map<String, Object>> privateLogList = new ArrayList<>();
                List<Map<String, Object>> publicLogList = new ArrayList<>();

                List<Map<String, Object>> existingList = (List<Map<String, Object>>) sourceAsMap.getOrDefault("worklog", new ArrayList<>());
                for(Map<String, Object> info:existingList){
                    if(info.get("access").equals("public")){
                        info.remove("access");
                        publicLogList.add(info);
                    }else{
                        info.remove("access");
                        privateLogList.add(info);
                    }
                }
                workflowLogs.put("public",publicLogList);
                workflowLogs.put("private",privateLogList);
            }catch (Exception e){
                throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "worklog.entry.error");
            }
            }
        return new ResponseDTO(true,workflowLogs,null);
    }


    private Map<String, Object> flattenJson(Map json) throws Exception {
        JsonNode root = new ObjectMapper().valueToTree(json);
        Map<String, String> result = new HashMap<>();
        Map<String, Object> response = new HashMap<>();

        flatten("", root, result,response);
        return response;
    }

    private void flatten(String prefix, JsonNode node, Map<String, String> out,Map<String, Object> response) {

        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();

                if(entry.getKey().equals("public_log")||entry.getKey().equals("private_log")){
                    response.put(entry.getKey(),entry.getValue());
                }
                flatten(prefix + entry.getKey() + "_", entry.getValue(), out,response);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                flatten(prefix + i + "_", node.get(i), out,response);
            }
        } else {
            String key = prefix.endsWith("_") ? prefix.substring(0, prefix.length() - 1) : prefix;
            out.put(key, node.asText());
        }
    }

	@Override
	public Map getAlertVolumeGraph(AlertVolumeGraphReqDTO volumeGraphReqDTO) {
        Map<String,Object> response=new HashMap<>();
        response.put("title","Alert Volume Over Time");
        response.put("checked",true);

		List<String> severities = Arrays.asList("Critical", "High", "Low", "Medium");
		String startTime = LocalDateAndTimeUtils.locatDateAndTime_7(volumeGraphReqDTO.getStartTime());
		String endTime = LocalDateAndTimeUtils.locatDateAndTime_7(volumeGraphReqDTO.getEndTime());

	    SearchRequest searchRequest = new SearchRequest(Constants.ALERT_SCHEMA_NAME);
	    SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
	    searchSourceBuilder.size(0);

	    searchSourceBuilder.query(QueryBuilders.rangeQuery("timestamp")
	            .gte(startTime)
	            .lte(endTime));

	    DateHistogramAggregationBuilder dateHistogram = AggregationBuilders
	            .dateHistogram("severities_time")
	            .field("timestamp")
	            .fixedInterval(DateHistogramInterval.MINUTE)
	            .minDocCount(1);

	    TermsAggregationBuilder severityAgg = AggregationBuilders
	            .terms("by_severity")
	            .field("severity")
	            .size(10)
	            .order(BucketOrder.key(true));

	    dateHistogram.subAggregation(severityAgg);
	    searchSourceBuilder.aggregation(dateHistogram);
	    searchRequest.source(searchSourceBuilder);


	    try {
	        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
	        ParsedDateHistogram dateHistogramAgg = searchResponse.getAggregations().get("severities_time");

	        List<Map<String, Object>> responseList = dateHistogramAgg.getBuckets()
	            .stream()
	            .map(bucket -> {
	                String time = bucket.getKeyAsString().substring(11, 16);

	                Map<String, Object> result = severities.stream()
	                        .collect(Collectors.toMap(
	                                severity -> severity,
	                                severity -> 0L,
	                                (a, b) -> b,
	                                LinkedHashMap::new
	                        ));
	                result.put("time", time);

	                ParsedStringTerms severityTerms = bucket.getAggregations().get("by_severity");
	                severityTerms.getBuckets().forEach(severityBucket -> {
	                    String severityKey = severityBucket.getKeyAsString();
	                    long count = severityBucket.getDocCount();
	                    if (result.containsKey(severityKey)) {
	                        result.put(severityKey, count);
	                    }
	                });

	                return result;
	            })
	            .collect(Collectors.toList());
            response.put("data",responseList);
	        return response;

	    } catch (IOException e) {
	       LOG.error("exception in case of alerts info fetching {}",e);
	    }
            return response;
	}
	
	@Override
	public ResponseDTO getAlertHeaderWithCount() {
	    List<HeaderFieldResponseDTO> responseList = new ArrayList<>();

	    try {
	 
	        GetAliasesRequest aliasRequest = new GetAliasesRequest(Constants.ALERT_SCHEMA_NAME);
	        GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
	        Set<String> indices = aliasResponse.getAliases().keySet();

	        if (indices.isEmpty()) {
	            return new ResponseDTO(true, Collections.emptyList(), null);
	        }

	        GetMappingsRequest getMappingsRequest = new GetMappingsRequest().indices(indices.toArray(new String[0]));
	        GetMappingsResponse getMappingsResponse = restHighLevelClient.indices().getMapping(getMappingsRequest, RequestOptions.DEFAULT);

	        MappingMetadata mappingMetadata = getMappingsResponse.mappings().values().iterator().next();
	        Map<String, Object> properties = (Map<String, Object>) mappingMetadata.getSourceAsMap().get("properties");
            if(properties==null || properties.isEmpty()){
                return new ResponseDTO(true, Collections.emptyList(), null);
            }
	        Set<String> fieldPaths = new HashSet<>();
	        extractFields("", properties, fieldPaths);

	        List<String> allFields = new ArrayList<>(fieldPaths);
	        int batchSize = 20;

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

	            ParsedGlobal globalAgg = searchResponse.getAggregations().get("all_docs");
	            for (String field : batch) {
	                ParsedCardinality cardinalityAgg = globalAgg.getAggregations().get(field + "_cardinality");
	                long distinctCount = cardinalityAgg.getValue();
	                responseList.add(new HeaderFieldResponseDTO(field, distinctCount));
	            }
	        }

	    } catch (Exception e) {
	        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
	    }

	    return new ResponseDTO(true, Map.of("Alert Metadata",responseList), null);
	}

	@SuppressWarnings("unchecked")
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
	 


    private boolean updateAlert(SearchResponse alertSearchResponse, Map<String, Object> alert) {
        String index = alertSearchResponse.getHits().getHits()[0].getIndex();
        String id = alertSearchResponse.getHits().getHits()[0].getId();
        UpdateRequest updateRequest = new UpdateRequest(index, id).doc(alert);
        UpdateResponse updateResponse;
        try {
            updateResponse = restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
            if (updateResponse.getResult() == DocWriteResponse.Result.UPDATED)
                return true;
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public SearchResponse getAlert(String alertId) {

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        TermQueryBuilder termQuery = QueryBuilders.termQuery("alertId", alertId);
        searchSourceBuilder.query(termQuery);

        searchRequest.source(searchSourceBuilder);
        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    private boolean saveAlertTag(List<String> tags) {
        if (tags == null || tags.isEmpty()) return false;

        List<AlertTagEntity> existingTags = alertTagRepository.findByNameIn(tags);
        Set<String> existingTagNames = existingTags.stream()
                .map(AlertTagEntity::getName)
                .collect(Collectors.toSet());

        List<AlertTagEntity> newTags = tags.stream()
                .filter(tag -> !existingTagNames.contains(tag))
                .distinct()
                .map(tag -> {
                    AlertTagEntity entity = new AlertTagEntity();
                    entity.setName(tag);
                    return entity;
                })
                .collect(Collectors.toList());

        if (!newTags.isEmpty()) alertTagRepository.saveAll(newTags);

        return true;
    }


    @Override
    public ResponseDTO applyTagsOnAlert(AddAlertTagDTO addAlertTagDTO) {
        SearchResponse alertSearchResponse = getAlert(addAlertTagDTO.getAlertId());
        Map<String, Object> alert = alertSearchResponse.getHits().getHits()[0].getSourceAsMap();
        List<String> existingTags =alert.get("alertTags") !=null ? (List) alert.get("alertTags"): new ArrayList<>();
        List<String> uniqueTags = Stream.concat(existingTags.stream(), addAlertTagDTO.getAlertTags().stream()).distinct().collect(Collectors.toList());
        alert.put("alertTags",uniqueTags);
        updateAlert(alertSearchResponse,alert);
        saveAlertTag(addAlertTagDTO.getAlertTags());
        return new ResponseDTO(true, "Tag applied successfully", null);
    }
    @Override
    public ResponseDTO getAlertTags() {
        List<AlertTagEntity> alertTag = alertTagRepository.findAll();
        Set<String> alertTags = alertTag.stream().map(AlertTagEntity::getName).collect(Collectors.toSet());
        return new ResponseDTO(true,Map.of("alertTags",alertTags ),null);
    }

	@Override
	public ResponseDTO saveAndUpdateAlertView(AlertCustomViewDTO customViewDTO) {
	    AlertCustomViewEntity alertViewEntity;
	    Map<String, Object> response=new HashMap<>();
	    if (customViewDTO.getId() != null) {
	        AlertCustomViewEntity existingEntity = alertCustomViewRepository.findById(customViewDTO.getId())
	            .orElseThrow(() -> new CatsCustomException(
	                new IllegalArgumentException("Data does not exist for this ID"),
	                HttpStatus.BAD_REQUEST.toString(),
	                "data.not.found"
	            ));

	        modelMapper.map(customViewDTO, existingEntity); 
	        alertViewEntity = existingEntity;
	        response.put("message", " Alert view update successfully.");
	    } else {
	    	boolean alertcustomentity = alertCustomViewRepository.existsByName(customViewDTO.getName());
	    	if (alertcustomentity) {
	    	    throw new CatsCustomException(
	    	            new IllegalArgumentException("Alert entity already exists!"),
	    	            HttpStatus.BAD_REQUEST.toString(),
	    	            "alert.entity.exists"
	    	    );

	    	}

	        alertViewEntity = modelMapper.map(customViewDTO, AlertCustomViewEntity.class);
	        response.put("message", " Alert view save successfully.");
	    }

	    alertCustomViewRepository.save(alertViewEntity);
	
	    return new  ResponseDTO(true, response, null);
	}

	@Override
	public ResponseDTO getViewDropDown() {
		List<Map<String, String>> list = Optional.ofNullable(alertCustomViewRepository.findAll())
			    .orElse(Collections.emptyList())
			    .stream()
			    .filter(entity -> entity.getName() != null && entity.getId() != null)
			    .map(entity -> {
			        Map<String, String> map = new HashMap<>();
			        map.put("id", entity.getId());
			        map.put("name", entity.getName());
			        return map;
			    })
			    .toList();
		
		return new ResponseDTO(true, list, null);
	}

	@Override
	public ResponseDTO getViewDropDownViewDetails(String id) {
		if (id == null) {
		    throw new CatsCustomException(
		        new IllegalArgumentException("Id must not be null"),
		        HttpStatus.BAD_REQUEST.toString(),
		        "data.not.found"
		    );
		}
        AlertCustomViewEntity existingEntity = alertCustomViewRepository.findById(id)
	            .orElseThrow(() -> new CatsCustomException(
	                new IllegalArgumentException("Data does not exist for this ID"),
	                HttpStatus.BAD_REQUEST.toString(),
	                "data.not.found"
	            ));
  
		return new ResponseDTO(true, modelMapper.map(existingEntity, AlertCustomViewDTO.class), null);
	}

	@Override
	public ResponseDTO isUniqueData(String name) {
		if (name == null) {
		    throw new CatsCustomException(
		        new IllegalArgumentException("name must not be null"),
		        HttpStatus.BAD_REQUEST.toString(),
		        "data.not.found"
		    );
		}
		boolean existsByName = alertCustomViewRepository.existsByName(name);
		return new ResponseDTO(true, existsByName, null);
	}

    @Override
    public ResponseDTO getWidgetData(String moduleName, String kpiName) {
    	
    	
    	WidgetEntity moduleNameAndKpiName = widgetRepository.findByModuleNameAndKpiName(moduleName, kpiName)
    			.orElseThrow(() -> new CatsCustomException(
    	                new IllegalArgumentException("Data does not exist"),
    	                HttpStatus.BAD_REQUEST.toString(),
    	                "data.not.found"
    	            ));
        return new ResponseDTO(true, moduleNameAndKpiName.getKpi(), null);
    }
    public ResponseDTO getInstanceDetails(String runbookId)
    {
    	List<RunbookInstanceEntity> entities = runbookInstanceRepository.findByRunbookId(runbookId);
    	List<RunbookInstanceEntity> instances =
    	        entities.stream()
    	                .filter(e -> e.getInstance() != null && e.getEndTime() != null)
    	                .collect(Collectors.groupingBy(
    	                        RunbookInstanceEntity::getInstance,
    	                        Collectors.maxBy(
    	                                Comparator.comparing(RunbookInstanceEntity::getEndTime)
    	                        )
    	                ))
    	                .values()
    	                .stream()
    	                .filter(Optional::isPresent)
    	                .map(Optional::get)
    	                .toList();
    	List<RunbookInstanceDTO>details = instances.stream()
                .map(instance -> modelMapper.map(instance, RunbookInstanceDTO.class))
                .toList();
    	Map<String,Object> response = new HashMap<>();
    	response.put(Constants.COUNT,details.size());
    	response.put(Constants.INSTANCES,details);
    	return new ResponseDTO(true,response,null);
    }
  
    public ResponseDTO getRunbookDetails(int page, int size, String alertId) {


        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        sourceBuilder.query(QueryBuilders.termQuery(Constants.ALERT_ID, alertId));
        sourceBuilder.fetchSource(new String[]{Constants.ALERT_NAME}, null);

        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            throw new CatsCustomException(
                    e,
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    "validate.inputs"
            );
        }

        String alertName = (String) searchResponse.getHits()
                .getHits()[0]
                .getSourceAsMap()
                .get(Constants.ALERT_NAME);

       

        AlertDefinitionEntity alertDefinition =
                alertDefinitionRepository.findByAlertName(alertName)
                        .orElseThrow(() -> new CatsCustomException(
                                new IllegalArgumentException("Alert name must be unique and valid"),
                                HttpStatus.BAD_REQUEST.toString(),
                                "missing.request.body.msg.invaliddata"
                        ));

        List<AlertDefinitionEntity.AlertAction> actions =
                alertDefinition.getAlertActions().stream()
                        .filter(AlertDefinitionEntity.AlertAction::isRunbook)
                        .collect(Collectors.toList());

        if (actions == null || actions.isEmpty()) {
            return new ResponseDTO(true, Map.of(
                    Constants.COUNT, 0,
                    Constants.RUNBOOKS, List.of()
            ), null);
        }

       

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, actions.size());

        if (fromIndex >= actions.size()) {
            return new ResponseDTO(true, Map.of(
                    Constants.COUNT, actions.size(),
                    Constants.RUNBOOKS, List.of()
            ), null);
        }

        List<AlertDefinitionEntity.AlertAction> pagedActions =
                actions.subList(fromIndex, toIndex);

       

        List<String> pagedRunbookIds =
                pagedActions.stream()
                        .map(a -> alertId + "---" + a.getRunbookId())
                        .collect(Collectors.toList());

     

        List<RunbookCountDTO> counts =
                runbookInstanceRepository.countByRunbookIds(pagedRunbookIds);

        Map<String, Long> runbookCountMap =
                counts.stream()
                        .collect(Collectors.toMap(
                                RunbookCountDTO::getRunbookId,
                                RunbookCountDTO::getCount
                        ));

      
        List<RunbookDTO> result = new ArrayList<>();

        for (AlertDefinitionEntity.AlertAction action : pagedActions) {

            if (action.getRunbookId() == null || action.getRunbookId().isEmpty()) {
                throw new CatsCustomException(
                        new IllegalArgumentException("Runbook id must not be null or empty"),
                        HttpStatus.BAD_REQUEST.toString(),
                        "runbook.valid.error"
                );
            }

            String fullRunbookId = alertId + "---" + action.getRunbookId();

            long instanceCount =
                    runbookCountMap.getOrDefault(fullRunbookId, 0L);

            Optional<RunbookInstanceEntity> latestInstance =
                    runbookInstanceRepository
                            .findTopByRunbookIdOrderByEndTimeDesc(fullRunbookId);

            String lastRuntime =
                    latestInstance.map(RunbookInstanceEntity::getEndTime)
                            .orElse(null);

            RunbookDTO dto = new RunbookDTO();
            dto.setRunbookId(fullRunbookId);
            dto.setRunbookName(action.getRunbookName());
            dto.setInstanceCount(instanceCount);
            dto.setLastRunTime(lastRuntime);

            result.add(dto);
        }

     

        Map<String, Object> response = new HashMap<>();
        response.put(Constants.COUNT, actions.size()); 
        response.put(Constants.RUNBOOKS, result);     

        return new ResponseDTO(true, response, null);
    }

    public ResponseDTO saveInstanceDetails(Map<String, Object> instance)
    {
    	RunbookInstanceEntity entity =new RunbookInstanceEntity();
    	entity.setRunbookId((String) instance.get("runbook_id"));
    	entity.setInstance((String) instance.get("instance"));
    	entity.setStatus((String) instance.get("status"));
    	entity.setStartTime((String) instance.get("start_time"));
    	entity.setEndTime((String) instance.get("end_time"));
    	entity.setErrorMessage((String) instance.get("error_message"));
    	runbookInstanceRepository.save(entity);
    	return new ResponseDTO(true,"Runbook Instance save successfully",null);
    	
    }

    /***
     *
     * @param ticketId  In this api accept ticket id but actually its ref
     *                  we fetch using ref
     * @return Details of integration
     */
    @Override
    public ResponseDTO getAlertWorklogDetails(String ticketId) {
       IntegrationEntity integration =integrationRepository.findByRef(ticketId).orElseThrow(() -> new CatsCustomException(
                new IllegalArgumentException("Data does not exist"),
                HttpStatus.BAD_REQUEST.toString(),
                "data.not.found"
        ));
        return new ResponseDTO(true,modelMapper.map(integration,WorklogDetailsDTO.class),null);
    }

    /**
     *
     * @param ticketId  In this api accept ticket id but actually its ref
     *                  we fetch using ref
     * @return  public and private logs
     */

    private ResponseDTO getPublicAndPrivateWorklog(String ticketId) {
        IntegrationEntity integration =integrationRepository.findByRef(ticketId).orElseThrow(() -> new CatsCustomException(
                new IllegalArgumentException("Data does not exist"),
                HttpStatus.BAD_REQUEST.toString(),
                "data.not.found"
        ));

        return new ResponseDTO(true,Map.of("public",integration.getPublicLog(),"private",integration.getPrivateLog()),null);
    }

//    @Override
//    public ResponseDTO getAlertCount() {
//        CountRequest countRequest = new CountRequest(IndicesEnum.ALERTS.toString());
//
//        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
//        searchSourceBuilder.query(QueryBuilders.existsQuery(Constants.TIMESTAMP));
//
//        countRequest.source(searchSourceBuilder);
//        CountResponse countResponse = null;
//        try {
//            countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
//        } catch (IOException e) {
//            LOG.error("Elasticsearch count failed", e);
//        }
//        long alertCount = countResponse.getCount();
//        Map<String, Long> responseData = new HashMap<>();
//        responseData.put(Constants.TOTAL_COUNT, alertCount);
//
//        return new ResponseDTO(true, responseData, null);
//    }

    @Override
    public ResponseDTO getAlertCount() {

        Map<String, Long> responseData = new HashMap<>();
        long totalCount = 0L;

        try {
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            // Base filter
            searchSourceBuilder.query(QueryBuilders.existsQuery(Constants.TIMESTAMP));

            // Aggregation on severity
            TermsAggregationBuilder severityAgg =
                    AggregationBuilders.terms("severity_count")
                            .field("severity")   // <-- exact key
                            .size(20);

            searchSourceBuilder.aggregation(severityAgg);
            searchSourceBuilder.size(0); // aggregation-only query

            SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.toString());
            searchRequest.source(searchSourceBuilder);

            SearchResponse searchResponse =
                    restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            if (searchResponse != null && searchResponse.getAggregations() != null) {

                Terms terms = searchResponse.getAggregations().get("severity_count");

                if (terms != null) {
                    for (Terms.Bucket bucket : terms.getBuckets()) {
                        String severity = bucket.getKeyAsString();
                        long count = bucket.getDocCount();

                        responseData.put(severity, count);
                        totalCount += count;
                    }
                }
            }

        } catch (Exception e) {
            return new ResponseDTO(true, responseData, null);
        }

        // Final total
        responseData.put(Constants.TOTAL_COUNT, totalCount);

        return new ResponseDTO(true, responseData, null);
    }


    @Override
    public ResponseDTO getAlertList() {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.toString());
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(QueryBuilders.existsQuery(Constants.TIMESTAMP));
        searchSourceBuilder.fetchSource(
                new String[]{
                        Constants.ALERT_NAME,
                        Constants.ALERT_ID,
                        Constants.ALERT_STATUS,
                        Constants.SCHEMA_NAME,
                        Constants.SEVERITY
                },
                null
        );
        searchSourceBuilder.size(10000);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            LOG.error("Elasticsearch search failed", e);
            return new ResponseDTO(false, null, new CustomErrorResponseDTO(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Elasticsearch search failed","Elasticsearch search getting failed "));
        }
        List<AlertListDTO> responseData = new ArrayList<>();
        for (SearchHit hit : searchResponse.getHits().getHits()) {
            Map<String, Object> source = hit.getSourceAsMap();
            AlertListDTO dto = new AlertListDTO(
                    (String) source.get(Constants.ALERT_NAME),
                    (String) source.get(Constants.ALERT_ID),
                    (String) source.get(Constants.ALERT_STATUS),
                    (String) source.get(Constants.SCHEMA_NAME),
                    (String) source.get(Constants.SEVERITY)
            );
            responseData.add(dto);
        }
        return new ResponseDTO(true, responseData, null);
    }

    @Override
    public ResponseDTO getAlertList(String searchAfterKey) {
        List<AlertListDTO> result = new ArrayList<>();
        int batchSize = 10;

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(QueryBuilders.existsQuery(Constants.TIMESTAMP));
        searchSourceBuilder.fetchSource(
                new String[]{
                        Constants.ALERT_NAME,
                        Constants.ALERT_ID,
                        Constants.ALERT_STATUS,
                        Constants.SCHEMA_NAME,
                        Constants.SEVERITY,
                        Constants.TIMESTAMP
                },
                null
        );
        searchSourceBuilder.size(batchSize);
        searchSourceBuilder.sort(Constants.TIMESTAMP, SortOrder.DESC);

        if (searchAfterKey != null && !searchAfterKey.isEmpty()) {
            searchSourceBuilder.searchAfter(new Object[]{searchAfterKey});
        }

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.toString());
        searchRequest.source(searchSourceBuilder);

        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            LOG.error("Elasticsearch search failed", e);
            return new ResponseDTO(false, null, new CustomErrorResponseDTO(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Elasticsearch search failed", "Elasticsearch search getting failed "));
        }

        SearchHit[] hits = response.getHits().getHits();
        String nextSearchAfter = null;

        for (SearchHit hit : hits) {
            Map<String, Object> src = hit.getSourceAsMap();

            AlertListDTO dto = new AlertListDTO();
            dto.setAlertName((String) src.get(Constants.ALERT_NAME));
            dto.setAlertId((String) src.get(Constants.ALERT_ID));
            dto.setAlertStatus((String) src.get(Constants.ALERT_STATUS));
            dto.setSchemaName((String) src.get(Constants.SCHEMA_NAME));
            dto.setSeverity((String) src.get(Constants.SEVERITY));

            result.add(dto);
        }

        if (hits.length == batchSize) {
            Object[] sortValues = hits[hits.length - 1].getSortValues();
            if (sortValues != null && sortValues.length > 0) {
                nextSearchAfter = sortValues[0].toString();
            }
        }
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put(Constants.SEARCH_AFTER_KEY, nextSearchAfter);
            responseMap.put(Constants.ALERT_SCHEMA_NAME, result);
            return new ResponseDTO(true, responseMap, null);

    }

    @Override
    public Map<String, Object> getPaginatedAlert(AlertRequestDTO alertRequestDTO) {

        LOG.info("Alert method call");
        Map<String, Object> response = new HashMap<>();
        response.put(Constants.TOTAL_COUNT, List.of());
        long before = alertRequestDTO.getEndTime() - alertRequestDTO.getStartTime();
        Instant instant = Instant.now().minusMillis(before);
        String starTime = LocalDateAndTimeUtils.locatDateAndTime_7(instant.toEpochMilli());
        LOG.info("FE passed time for event live data for alerts {} {} {}", alertRequestDTO.getStartTime(),
                alertRequestDTO.getEndTime(), starTime);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime));

        //global filter query
        if (alertRequestDTO.getFilterInfo() != null && !alertRequestDTO.getFilterInfo().isEmpty()) {
            for (Map.Entry<String, Set<String>> headerEntry : alertRequestDTO.getFilterInfo().entrySet()) {
                String headerName = headerEntry.getKey();
                Set<String> headerValues = headerEntry.getValue();
                if (headerValues != null && !headerValues.isEmpty()) {
                    TermsQueryBuilder headerTermsQuery = QueryBuilders.termsQuery(headerName, headerValues);
                    boolQuery.must(headerTermsQuery);
                }
            }
        }

        SearchRequest searchRequest = new SearchRequest(Constants.SOCKET_ALERT_INDEX);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(alertRequestDTO.getPage()*alertRequestDTO.getSize());
        searchSourceBuilder.size(alertRequestDTO.getSize());
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.sort("timestamp", SortOrder.DESC);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            LOG.error("exception occurred while connecting with elastic for alert query {}",e);
        }
        SearchHits searchHits = searchResponse.getHits();
        Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
        if (!extractedResponse.isEmpty()) {
            response.put("rows", extractedResponse.get("rows"));
        }
        response.put(Constants.TOTAL_COUNT, searchHits.getTotalHits().value);
        //socketComponent.sendMessage(room, "get_alert_message",response);
        return response;

    }
}
