package com.in2it.cats.workstation.serviceImpl;

import com.in2it.cats.workstation.constants.Constants;

import com.in2it.cats.workstation.entity.DomainEntity;
import com.in2it.cats.workstation.entity.MasterSchemaEntity;
import com.in2it.cats.workstation.entity.SubDomainEntity;
import com.in2it.cats.workstation.enums.SystemOverviewEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.repository.*;
import com.in2it.cats.workstation.service.SystemOverviewService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;

import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;

import org.elasticsearch.action.search.MultiSearchRequest;
import org.elasticsearch.action.search.MultiSearchResponse;

import org.elasticsearch.client.RequestOptions;

import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.metrics.Sum;

import org.springframework.stereotype.Service;


import java.io.IOException;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.repository.MappingOfIndexRepository;
import com.in2it.cats.workstation.repository.MasterSchemaRepository;
import java.util.List;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class SystemOverviewServiceImpl implements SystemOverviewService {
    private static final Logger log = LogManager.getLogger(SystemOverviewServiceImpl.class);
    private final RestHighLevelClient restHighLevelClient;

    private final DomainRepository domainRepository;
    private final MasterSchemaRepository masterSchemaRepository;
    private final MongoTemplate mongoTemplate;
    private final MappingOfIndexRepository mappingOfIndexRepository;
    private final SubDomainRepository subDomainRepository;
    List<String> excludedIndexes = List.of(
            IndicesEnum.CVE_VULNERABILITIES.toString(),
            IndicesEnum.VENDOR_DEVICE_DETAILS.toString(),
            IndicesEnum.VENDOR_DEVICE_MAPPING_ERROR.toString(),
            IndicesEnum.VENDOR_DEVICE_MAPPING_SUCCESS.toString(),
            IndicesEnum.VENDOR_DEVICE_UPLOAD_CSV_STATUS.toString(),
            IndicesEnum.ALERTS.toString(),
            IndicesEnum.EVENTS.toString(),
            IndicesEnum.CONNECTION_DLQ.toString(),
            IndicesEnum.EVENTS_GRP.toString()
    );

    @Override
    public ResponseDTO getTechnologyOverview(OverviewRequestDTO overviewRequestDTO) {
        Set<String>  domains=new HashSet<>();

        if(overviewRequestDTO.getDomain().equalsIgnoreCase(Constants.ALL)){
            domains=getDomainName(overviewRequestDTO.getDomain());
        }else{
            domains= getsubDomain(overviewRequestDTO.getDomain());
        }

        Map<String, Object> overviewResponse =
                domains.parallelStream()
                        .map(domain -> Map.entry(
                                domain,
                                ((List<OverviewMetricsDTO>) getDomainMetrices(
                                        domain,
                                        overviewRequestDTO.getStartTime(),
                                        overviewRequestDTO.getEndTime(),
                                        overviewRequestDTO.getDomain()
                                ))
                                        .stream()
                                        .filter(dto -> dto.getCount() > 0)
                                        .collect(Collectors.toList())
                        ))
                        .filter(entry -> !((List<?>) entry.getValue()).isEmpty())
                        .collect(Collectors.toConcurrentMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
                        ));
        return new ResponseDTO(true,overviewResponse,null);
    }

    public Set<String> getsubDomain(String domain){
        Set<String> domainId= getDomainId(domain);
        Set<SubDomainEntity>  subDomains  =subDomainRepository.findByDomainIdIn(domainId);
        return    subDomains.stream().map(domainEntity->domainEntity.getSubDomainName()).collect(Collectors.toSet());
    }

    private List<OverviewMetricsDTO> getDomainMetrices(
            String domain, long startTime, long endTime, String currentDomain) {

        CompletableFuture<List<OverviewMetricsDTO>> future =
                CompletableFuture
                        .supplyAsync(() -> getLogCount(domain, startTime, endTime,currentDomain))
                        .thenCompose((OverviewMetricsDTO logMetric) -> {

                            if (logMetric == null || logMetric.getCount() <= 0) {
                                return CompletableFuture.<List<OverviewMetricsDTO>>
                                        completedFuture(Collections.emptyList());
                            }

                            CompletableFuture<OverviewMetricsDTO> events =
                                    CompletableFuture.supplyAsync(() -> getEventsCount(domain, startTime, endTime,currentDomain));

                            CompletableFuture<OverviewMetricsDTO> alerts =
                                    CompletableFuture.supplyAsync(() -> getAlertCount(domain, startTime, endTime,currentDomain));

                            CompletableFuture<OverviewMetricsDTO> incidents =
                                    CompletableFuture.supplyAsync(() -> getIncidentCount(domain, startTime, endTime, currentDomain));

                            CompletableFuture<OverviewMetricsDTO> openIncidents =
                                    CompletableFuture.supplyAsync(() -> getOpenIncidentCount(domain, startTime, endTime, currentDomain));

                            CompletableFuture<OverviewMetricsDTO> noiseReduction =
                                    CompletableFuture.supplyAsync(() -> getNoiseReductionPercentagev2(domain, startTime, endTime, currentDomain));

                            return CompletableFuture
                                    .allOf(events, alerts, incidents, openIncidents, noiseReduction)
                                    .thenApply(v -> List.<OverviewMetricsDTO>of(logMetric,events.join(),alerts.join(),incidents.join(),openIncidents.join(),noiseReduction.join()));
                        });

        return future.join();
    }


    private  OverviewMetricsDTO getLogCount(String domain,long startTime , long endTime, String currentDomain){
        Set<String> domains= getDomainName(domain);

        Set<String> domainIds= currentDomain.equalsIgnoreCase(Constants.ALL)?getDomainId(domain):getDomainId(currentDomain);

//        Set<String> domainIds=  getDomainId(domain);
        Set<String>  connectionAlias=  findAliasNamesByDomainIds(domainIds);
        CountDocumentsRequestDTO countDocumentsRequestDTO=new CountDocumentsRequestDTO(connectionAlias, domains, startTime, endTime,null, null,currentDomain);
        return new OverviewMetricsDTO(SystemOverviewEnum.TOTAL_LOGS.getValue(),countDocuments(countDocumentsRequestDTO),null) ;
    }

    private  OverviewMetricsDTO getEventsCount(String domain,long startTime , long endTime, String currentDomain){

//        Set<String> warehouseAliasNames=  warehouseAliasNames();
        Set<String> warehouseAliasNames=  Set.of(Constants.SOCKET_EVENT_INDEX);
        Set<String> domains= getDomainName(domain);
        CountDocumentsRequestDTO countDocumentsRequestDTO=new CountDocumentsRequestDTO(warehouseAliasNames, domains, startTime, endTime,null,null,currentDomain);

        return new OverviewMetricsDTO(SystemOverviewEnum.TOTAL_EVENTS.getValue(),countDocuments(countDocumentsRequestDTO),null) ;
    }

    private  OverviewMetricsDTO getAlertCount(String domain,long startTime , long endTime,  String currentDomain){
        Set<String> domains= getDomainName(domain);
        CountDocumentsRequestDTO countDocumentsRequestDTO=new CountDocumentsRequestDTO(Set.of(Constants.ALERT_SCHEMA_NAME), domains, startTime, endTime,null, null, currentDomain);
        return new OverviewMetricsDTO(SystemOverviewEnum.TOTAL_ALERTS.getValue(),countDocuments(countDocumentsRequestDTO),null) ;
    }

    private  OverviewMetricsDTO getIncidentCount(String domain,long startTime , long endTime,  String currentDomain){
        Set<String> domains= getDomainName(domain);
        CountDocumentsRequestDTO countDocumentsRequestDTO=new CountDocumentsRequestDTO(Set.of(Constants.ALERT_SCHEMA_NAME), domains, startTime, endTime,Constants.ALERT_STATUS,null, currentDomain);
        return new OverviewMetricsDTO(SystemOverviewEnum.TOTAL_INCIDENTS.getValue(),countDocuments(countDocumentsRequestDTO),null) ;
    }


    private  OverviewMetricsDTO getOpenIncidentCount(String domain,long startTime , long endTime,  String currentDomain){
        Set<String> domains= getDomainName(domain);
        CountDocumentsRequestDTO countDocumentsRequestDTO=new CountDocumentsRequestDTO(Set.of(Constants.ALERT_SCHEMA_NAME), domains, startTime, endTime,null,Constants.TICKET_ID, currentDomain);
        return new OverviewMetricsDTO(SystemOverviewEnum.OPEN_INCIDENTS.getValue(),countDocuments(countDocumentsRequestDTO),null) ;
    }


    private  OverviewMetricsDTO getNoiseReductionPercentage(String domain,long startTime , long endTime,  String currentDomain) {
        double currentCount = getIncidentCount(domain,startTime,endTime, currentDomain).getCount();
        long[] previousTime = getPreviousWindow(startTime, endTime);
        double previousCount = getIncidentCount(domain,previousTime[0], previousTime[1], currentDomain).getCount();
        return new OverviewMetricsDTO(SystemOverviewEnum.NOISE_REDUCTION.getValue(), 0, getFormatedPercentage(previousCount, currentCount));
    }

    private  OverviewMetricsDTO getNoiseReductionPercentagev2(String domain,long startTime , long endTime,  String currentDomain) {
        try {
            OverviewMetricsDTO logs = getLogCount(domain, startTime, endTime, currentDomain);
            double logCounts = logs.getCount();
            OverviewMetricsDTO alerts = getAlertCount(domain, startTime, endTime, currentDomain);
            double alertsCounts = alerts.getCount();

            double percentageVal = ((logCounts - alertsCounts) / logCounts) * 100;
            String totalPercnt=new DecimalFormat(Constants.DECIMAL_FORMAT).format(percentageVal);
//            return new OverviewMetricsDTO(SystemOverviewEnum.NOISE_REDUCTION.getValue(), 0, percentageVal + "%");
            return new OverviewMetricsDTO(SystemOverviewEnum.NOISE_REDUCTION.getValue(), Double.parseDouble(totalPercnt), formatPercentage(percentageVal));
        }catch(Exception e){
            return new OverviewMetricsDTO(SystemOverviewEnum.NOISE_REDUCTION.getValue(), 0, "N/A");
        }
    }




    @Override
    public ResponseDTO getTotalAction(long startTime, long endTime) {

        long[] prevWindow = getPreviousWindow(startTime, endTime);

        List<Double> sums = getIncidentSumsBatch(
                List.of(
                        new TimeWindowDTO(startTime, endTime),
                        new TimeWindowDTO(prevWindow[0], prevWindow[1])
                )
        );

        double currentCount = sums.get(0);
        double previousCount = sums.get(1);

        OverviewMetricsDTO dto = new OverviewMetricsDTO();
        dto.setCount(currentCount);
        dto.setTitle(SystemOverviewEnum.TOTAL_ACTIONS.getValue());
        dto.setPercentage(getFormatedPercentage(previousCount, currentCount));
        Map<String,Object> map = new HashMap<>();
        map.put("title",dto.getTitle());
        map.put("count",(dto.getCount() == 0.0) ? "N/A" : dto.getCount());
        map.put("percentage",dto.getPercentage());
        return new ResponseDTO(true, map, null);
    }

    @Override
    public ResponseDTO getNoiseReduction(long startTime, long endTime) {
try {
    List<String> indices = mappingOfIndexRepository.findAllFriendlyNames();
    OverviewMetricsDTO overviewMetricsData = calculateMetrics(indices, startTime, endTime, SystemOverviewEnum.TOTAL_LOGS);
    double logs = overviewMetricsData.getCount();
    String currentStart = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
    String currentEnd = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);
    double alert = getAlertCount(currentStart, currentEnd, false, false);
    double percentageVal = ((logs - alert) / logs) * 100;


    long[] currentPrevWindow = getPreviousWindow(startTime, endTime);

    OverviewMetricsDTO previousOverviewMetricsData = calculateMetrics(indices, currentPrevWindow[0], currentPrevWindow[1], SystemOverviewEnum.TOTAL_LOGS);
    double previousLogs = previousOverviewMetricsData.getCount();
    String previousStart = LocalDateAndTimeUtils.locatDateAndTime_7(currentPrevWindow[0]);
    String previousEnd = LocalDateAndTimeUtils.locatDateAndTime_7(currentPrevWindow[1]);
    double previousAlert = getAlertCount(previousStart, previousEnd, false, false);
    double previousPercentageVal = ((previousLogs - previousAlert) / previousLogs) * 100;



//
//
//        long[] currentPrevWindow = getPreviousWindow(startTime, endTime);
//        long[] previousPrevWindow = getPreviousWindow(
//                currentPrevWindow[0], currentPrevWindow[1]);
//
//        List<Double> sums = getIncidentSumsBatch(
//                List.of(
//                        new TimeWindowDTO(startTime, endTime),
//                        new TimeWindowDTO(currentPrevWindow[0], currentPrevWindow[1]),
//                        new TimeWindowDTO(previousPrevWindow[0], previousPrevWindow[1])
//                )
//        );
//
//        double current = sums.get(0);
//        double previous = sums.get(1);
//        double prevPrev = sums.get(2);
//
//        Optional<Double> currentPercentageDifference =
//                calculateNoiseReductionPercentage(previous, current);
//
//        Optional<Double> previousPercentageDifference =
//                calculateNoiseReductionPercentage(prevPrev, previous);
//
//        String currentFormatted =
//                getFormatedPercentage(previous, current);
//
//        String noiseReduction =
//                getFormatedPercentage(
//                        previousPercentageDifference.orElse(0.0),
//                        currentPercentageDifference.orElse(0.0)
//                );

    Map<String, String> response = new HashMap<>();
    String percent = formatPercentage(previousPercentageVal);
    if(percent.contains("NaN")){
        percent = "0%";
    }
    String percentVal = formatPercentage(percentageVal);
    if(percentVal.contains("NaN")){
        percentVal = "0%";
    }
    response.put("noiseReduction", percentVal);
    response.put("percentage", percent);
    response.put("title", SystemOverviewEnum.NOISE_REDUCTION.getValue());
    return new ResponseDTO(true, response, null);
}catch(Exception e){
    Map<String, String> response = new HashMap<>();
    response.put("noiseReduction", "N/A");
    response.put("percentage", "N/A");
    response.put("title", SystemOverviewEnum.NOISE_REDUCTION.getValue());
    return new ResponseDTO(true, response, null);
}

     //   return new ResponseDTO(true, response, null);

    }


    private List<Double> getIncidentSumsBatch(List<TimeWindowDTO> windows) {

        MultiSearchRequest multiSearchRequest = new MultiSearchRequest();

        windows.forEach(w ->
                multiSearchRequest.add(
                        buildSumSearchRequest(w.getFrom(), w.getTo()))
        );

        try {
            MultiSearchResponse response =
                    restHighLevelClient.msearch(
                            multiSearchRequest, RequestOptions.DEFAULT);

            List<Double> results = new ArrayList<>();

            for (MultiSearchResponse.Item item : response.getResponses()) {

                if (item.isFailure()) {
                    log.error("msearch failure: {}",
                            item.getFailureMessage());
                    results.add(0.0);
                    continue;
                }

                Sum sum = item.getResponse()
                        .getAggregations()
                        .get(Constants.AGG_NAME);

                results.add(sum != null ? sum.getValue() : 0.0);
            }

            return results;

        } catch (IOException e) {
            log.error("msearch failed", e);
            return Collections.nCopies(windows.size(), 0.0);
        }
    }

    private SearchRequest buildSumSearchRequest(long from, long to) {

        SearchSourceBuilder source = new SearchSourceBuilder()
                .size(0)
                .query(QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                        .gte(from)
                        .lte(to)
                        .format(Constants.EPOCH_MILLIS))
                .aggregation(
                        AggregationBuilders.sum(Constants.AGG_NAME)
                                .field(Constants.INCIDENT_COUNT)
                                .missing(0)
                );

        return new SearchRequest(Constants.ALERT_SCHEMA_NAME).source(source);
    }



    private long[] getPreviousWindow(long startTime, long endTime) {
        long duration = endTime - startTime;
        return new long[]{startTime - duration, startTime};
    }

    private String getFormatedPercentage(double previousCount, double currentCount) {
        return calculateNoiseReductionPercentage(previousCount, currentCount)
                .map(this::formatPercentage)
                .orElse(Constants.NA);
    }

    private Optional<Double> calculateNoiseReductionPercentage(
            double previousCount,
            double currentCount) {

        if (previousCount <= 0) return Optional.empty();

        return Optional.of(
                ((previousCount - currentCount) / previousCount) * 100
        );
    }


    private String formatPercentage(double value) {
        return new DecimalFormat(Constants.DECIMAL_FORMAT)
                .format(value) + Constants.PERCENTILE;
    }

    public long countDocuments(CountDocumentsRequestDTO countDocumentsRequestDTO) {

        try {

            if (countDocumentsRequestDTO.getAliases() == null || countDocumentsRequestDTO.getAliases().isEmpty()) {
                log.error("Elasticsearch count: aliases must not be empty");
                return 0;
            }

            if (countDocumentsRequestDTO.getFromMillis() <= 0 || countDocumentsRequestDTO.getToMillis() <= 0) {
                log.error("Elasticsearch count: invalid time range fromMillis={} toMillis={}", countDocumentsRequestDTO.getFromMillis(), countDocumentsRequestDTO.getToMillis());
                return 0;
            }

            long startTime = Math.min(countDocumentsRequestDTO.getFromMillis(), countDocumentsRequestDTO.getToMillis());
            long endTime = Math.max(countDocumentsRequestDTO.getFromMillis(), countDocumentsRequestDTO.getToMillis());

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

            if (countDocumentsRequestDTO.getDomains() != null && !countDocumentsRequestDTO.getDomains().isEmpty()) {

                if (countDocumentsRequestDTO.getCurrentDomain().equalsIgnoreCase(Constants.ALL)) {
                    boolQuery.filter(QueryBuilders.termsQuery(Constants.DOMAIN, countDocumentsRequestDTO.getDomains()));
                } else {
                    boolQuery.filter(QueryBuilders.termsQuery(Constants.SUB_DOMAIN, countDocumentsRequestDTO.getDomains()));
                }


            }

            boolQuery.filter(
                    QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                            .gte(startTime)
                            .lte(endTime)
            );

            if (countDocumentsRequestDTO.getAliases().contains(Constants.ALERT_SCHEMA_NAME)) {

                if (countDocumentsRequestDTO.getAlertStatus() != null && !countDocumentsRequestDTO.getAlertStatus().isBlank()) {
                    boolQuery.filter(
                            QueryBuilders.boolQuery()
                                    .mustNot(QueryBuilders.termQuery(countDocumentsRequestDTO.getAlertStatus(), Constants.RESOLVED))
                    );
                }

                if (countDocumentsRequestDTO.getTicketId() != null && !countDocumentsRequestDTO.getTicketId().isBlank()) {
                    boolQuery.filter(
                            QueryBuilders.existsQuery(countDocumentsRequestDTO.getTicketId())
                    );
                }

            }

            CountRequest countRequest = new CountRequest(countDocumentsRequestDTO.getAliases().toArray(new String[0]));
            countRequest.query(boolQuery);

            try {
                CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
                return countResponse.getCount();
            } catch (IOException e) {
                log.error("Elasticsearch count failed", e);
                return 0;
            }
        } catch (Exception e) {
            log.error("Elasticsearch count failed", e);
            return 0;
        }

    }

    private Set<String> getDomainId(String domain) {
        if (Constants.ALL.equalsIgnoreCase(domain)) {
            return domainRepository.findByNameIgnoreCaseNot(Constants.ALL).stream()
                    .map(DomainEntity::getId)
                    .collect(Collectors.toSet());
        }

        return Optional.ofNullable(domainRepository.findByName(domain))
                .map(domainEntity -> Set.of(domainEntity.getId()))
                .orElseGet(Set::of);
    }
    private Set<String> getDomainName(String domain) {
        if (domain != null && Constants.ALL.equalsIgnoreCase(domain.trim())) {
            return domainRepository.findAll().stream()
                    .map(DomainEntity::getName)
                    .filter(name -> name != null && !Constants.ALL.equalsIgnoreCase(name))
                    .collect(Collectors.toSet());
        }
        return Set.of(domain);
    }

    private Set<String> warehouseAliasNames() {
        return masterSchemaRepository
                .findByFriendlyNameNotIn(excludedIndexes)
                .stream()
                .map(MasterSchemaEntity::getFriendlyName)
                .collect(Collectors.toSet());
    }

    private Set<String> findAliasNamesByDomainIds(Set<String> domainIds) {

        List<ObjectId> domainObjectIds = domainIds.stream()
                .map(ObjectId::new)
                .toList();

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(
                        Criteria.where(Constants.DOMAIN_ID)
                                .in(domainObjectIds)
                ),
                context -> new Document(Constants.ADD_FIELDS,
                        new Document(
                                Constants.ADAPTER_ID_STR,
                                new Document(Constants.TO_STRING, "$" + Constants.ADAPTER_ID)
                        )
                ),
                Aggregation.lookup(
                        Constants.MAPPING_OF_INDEX,
                        Constants.ADAPTER_ID_STR,
                        Constants.ADAPTER_ID_LOOKUP,
                        Constants.MAPPINGS
                ),
                Aggregation.unwind(Constants.MAPPINGS),
                Aggregation.unwind(Constants.MAPPING_INDEX_CONNECTION_INFO),
                Aggregation.group()
                        .addToSet(Constants.FRIENDLY_NAME)
                        .as(Constants.FRIENDLY_NAMES)
        );

        AggregationResults<Document> results =
                mongoTemplate.aggregate(
                        aggregation,
                        Constants.TENANT_ADAPTER,
                        Document.class
                );

        Document doc = results.getUniqueMappedResult();

        return doc != null
                ? new HashSet<>(doc.getList(Constants.FRIENDLY_NAMES, String.class))
                : Set.of();
    }



    @Override
    public ResponseDTO getTotalAlarm(long startTime, long endTime) {
        return buildMetricResponse(startTime, endTime, false, SystemOverviewEnum.TOTAL_ALERTS.getValue(), false);
    }

    @Override
    public ResponseDTO getTotalIncident(long startTime, long endTime) {
        return buildMetricResponse(startTime, endTime, true, SystemOverviewEnum.TOTAL_INCIDENTS.getValue(), false);
    }

    @Override
    public ResponseDTO getOpenIncident(long startTime, long endTime) {
        return buildMetricResponse(startTime, endTime, true, SystemOverviewEnum.OPEN_INCIDENTS.getValue(), true);
    }

    private ResponseDTO buildMetricResponse(long startTime, long endTime, boolean requireTicketId, String title,
                                            boolean requireOpenStatus) {

        String currentStart = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
        String currentEnd = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);

        long duration = endTime - startTime;
        long previousStartTime = startTime - duration;

        String previousStart = LocalDateAndTimeUtils.locatDateAndTime_7(previousStartTime);
        String previousEnd = currentStart;

        double currentCount = getAlertCount(currentStart, currentEnd, requireTicketId, requireOpenStatus);
        double previousCount = getAlertCount(previousStart, previousEnd, requireTicketId, requireOpenStatus);

        OverviewMetricsDTO dto = new OverviewMetricsDTO();
        dto.setCount(currentCount);
        dto.setPercentage(getFormatedPercentage(previousCount,currentCount));
        dto.setTitle(title);
        Map<String,Object> map = new HashMap<>();
        map.put("title",dto.getTitle());
        map.put("count",(dto.getCount() == 0.0) ? "N/A" : dto.getCount());
        map.put("percentage",dto.getPercentage());
        return new ResponseDTO(true, map, null);
    }


    private double getAlertCount(String startTime, String endTime, boolean requireTicketId, boolean requireOpenStatus) {

        CountRequest countRequest = new CountRequest(IndicesEnum.ALERTS.getValue());

        BoolQueryBuilder query = QueryBuilders.boolQuery()
                .must(QueryBuilders.rangeQuery(Constants.TIMESTAMP).gte(startTime).lte(endTime));

        if (requireTicketId) {
            query.must(QueryBuilders.existsQuery(Constants.TICKET_ID));
        }
        if (requireOpenStatus) {
            query.mustNot(QueryBuilders.termQuery(Constants.ALERT_STATUS, Constants.ALERT_STATUS_RESOLVED));
        }

        countRequest.query(query);

        try {
            CountResponse response = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return response.getCount();
        } catch (Exception e) {
            log.error("Elasticsearch count failed", e);
            return 0;
//            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "validate.inputs");
        }
    }

    @Override
    public ResponseDTO getTotalLogsDetails(long startTime, long endTime) {
        List<String> indices = mappingOfIndexRepository.findAllFriendlyNames();
        OverviewMetricsDTO overviewMetricsData = calculateMetrics(indices, startTime, endTime, SystemOverviewEnum.TOTAL_LOGS);
        Map<String,Object> map = new HashMap<>();
        map.put("title",overviewMetricsData.getTitle());
        map.put("count",(overviewMetricsData.getCount() == 0.0) ? "N/A" : overviewMetricsData.getCount());
        map.put("percentage",overviewMetricsData.getPercentage());
        return new ResponseDTO(true, map,null);
    }

    @Override
    public ResponseDTO getTotalEventsDetails(long startTime, long endTime) {

//        List<String> indices = masterSchemaRepository.findAll().stream()
//                .map(MasterSchemaEntity::getFriendlyName)
//                .filter(Objects::nonNull)
//                .filter(name -> !excludedIndexes.contains(name))
//                .toList();

        OverviewMetricsDTO overviewMetricsData = calculateMetrics(List.of(Constants.SOCKET_EVENT_INDEX), startTime, endTime, SystemOverviewEnum.TOTAL_EVENTS);
        Map<String,Object> map = new HashMap<>();
        map.put("title",overviewMetricsData.getTitle());
        map.put("count",(overviewMetricsData.getCount() == 0.0) ? "N/A" : overviewMetricsData.getCount());
        map.put("percentage",overviewMetricsData.getPercentage());
        return new ResponseDTO(true, map,null);
    }

    private OverviewMetricsDTO calculateMetrics(List<String> indices, long startTime, long endTime, SystemOverviewEnum title)
    {
        OverviewMetricsDTO overviewMetricsDTO = new OverviewMetricsDTO();
        overviewMetricsDTO.setTitle(title.toString());

        if (indices == null || indices.isEmpty()) {
            overviewMetricsDTO.setCount(0);
            overviewMetricsDTO.setPercentage("0.00%");
            return overviewMetricsDTO;
        }

        String currentStart = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
        String currentEnd = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);
        String previousStart = LocalDateAndTimeUtils.locatDateAndTime_7(startTime - (endTime - startTime));

        double currentCount = getCount(indices, currentStart, currentEnd);
        double previousCount = getCount(indices, previousStart, currentStart);

        overviewMetricsDTO.setCount(currentCount);
        overviewMetricsDTO.setPercentage(getFormatedPercentage(previousCount,currentCount));

        return overviewMetricsDTO;
    }

    private double getCount(List<String> indices, String from, String to)
    {
        CountRequest countRequest = new CountRequest(indices.toArray(new String[0]));
        countRequest.query(
                QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                        .gte(from)
                        .lte(to)
        );
        try {
            return restHighLevelClient.count(countRequest, RequestOptions.DEFAULT).getCount();
        } catch (Exception e) {
            log.error("Elasticsearch count failed", e);
            return 0;
//            throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    private boolean hasOverviewData(List<OverviewMetricsDTO> metrics) {

        if (metrics == null || metrics.isEmpty())
            return false;

        return metrics.stream()
                .anyMatch(metric -> metric != null && metric.getCount() > 0);
    }


    @Override
    public ResponseDTO getDomains(
            long startTime, long endTime) {

        List<DomainEntity> masterDomains = domainRepository.findAll();

        List<DomainResponseDTO> response = new ArrayList<>();

        for (DomainEntity domainEntity : masterDomains) {

            String domainName = domainEntity.getName();

            List<OverviewMetricsDTO> metrics =
                    getDomainMetrices(domainName, startTime, endTime,"All");


            if (hasOverviewData(metrics)) {

                response.add(new DomainResponseDTO(
                        domainEntity.getId(),
                        domainEntity.getName()
                ));
            }
        }


        return new ResponseDTO(true, response,null);
    }


    @Override
    public ResponseDTO groupByConnectionName(RequestDTO requestDTO) throws IOException {
        Map<String, Long> responseMap = buildBarGraphData(requestDTO.getIndexes(),requestDTO.getStartTime(),requestDTO.getEndTime());
        Map<String, Object> transformedMap = convertToBarChartResponse(responseMap);
        return new ResponseDTO(true, transformedMap,null);
    }

    public static Map<String, Object> convertToBarChartResponse(Map<String, Long> inputMap) {

        List<String> xAxisData = new ArrayList<>();
        List<Long> seriesData = new ArrayList<>();

        // preserve insertion order if LinkedHashMap is used
        for (Map.Entry<String, Long> entry : inputMap.entrySet()) {
            xAxisData.add(entry.getKey());      // index/connection name
            seriesData.add(entry.getValue());   // count
        }

        Map<String, Object> seriesObj = new HashMap<>();
        seriesObj.put("name", "Source Type");
        seriesObj.put("type", "bar");
        seriesObj.put("data", seriesData);

        Map<String, Object> xAxis = new HashMap<>();
        xAxis.put("data", xAxisData);

        Map<String, Object> result = new HashMap<>();
        result.put("columns", List.of("Index", "Source Type"));
        result.put("xAxis", xAxis);
        result.put("series", List.of(seriesObj));

        Map<String, Object> response = new HashMap<>();
        response.put("result", result);

        return response;
    }


    private Map<String, Long> buildBarGraphData(
            List<String> indexList,
            long startTime,
            long endTime
    ) throws IOException {

        // Default indexes if not provided
        if(indexList == null || indexList.isEmpty()){
            indexList =  mappingOfIndexRepository.findAllFriendlyNames();
        }

        // Time filter
        RangeQueryBuilder rangeQuery = QueryBuilders.rangeQuery("timestamp")
                .gte(startTime)
                .lte(endTime);

        // Group by connectionName
        TermsAggregationBuilder connectionAgg =
                AggregationBuilders.terms("by_connection")
                        .field("connectionName")
                        .size(10000);

        // Build source
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(0);
        sourceBuilder.query(rangeQuery);
        sourceBuilder.aggregation(connectionAgg);

        // Multi-index search
        SearchRequest request = new SearchRequest(indexList.toArray(new String[0]));
        request.source(sourceBuilder);

        // Execute
        SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);

        // Parse result
        return parseBarAggs(response.getAggregations());
    }

    private Map<String, Long> parseBarAggs(Aggregations aggs) {

        Map<String, Long> barData = new LinkedHashMap<>();

        ParsedStringTerms connAgg = aggs.get("by_connection");

        for (Terms.Bucket bucket : connAgg.getBuckets()) {
            barData.put(bucket.getKeyAsString(), bucket.getDocCount());
        }

        return barData;
    }


    @Override
    public ResponseDTO logSchemaCompliance(RequestDTO requestDTO) throws IOException {

        if(requestDTO.getIndexes() == null || requestDTO.getIndexes().isEmpty()){
            requestDTO.setIndexes(mappingOfIndexRepository.findAllFriendlyNames());
        }
        Set<String> destinationIndex = warehouseAliasNames();
        List<String> destinationIndexList
                = destinationIndex.stream().collect(Collectors.toList());
        Map<String, Map<String, Long>> responseMap =   trackIndexWiseMovementByAlias(requestDTO.getStartTime(),requestDTO.getEndTime(),requestDTO.getIndexes(),destinationIndexList, "timestamp");
        Map<String, Object> modifiedResponse = convertToMultiLineChart(responseMap);

        return new ResponseDTO(true, modifiedResponse,null);
    }

    public static Map<String, Object> convertToMultiLineChart(
            Map<String, Map<String, Long>> inputMap
    ) {

        List<String> xAxisData = new ArrayList<>();

        List<Long> sourceSeries = new ArrayList<>();
        List<Long> movedSeries = new ArrayList<>();
        List<Long> pendingSeries = new ArrayList<>();

        for (Map.Entry<String, Map<String, Long>> entry : inputMap.entrySet()) {
            String indexAlias = entry.getKey();
            Map<String, Long> values = entry.getValue();

            xAxisData.add(indexAlias);

            // ✅ all keys preserved
            sourceSeries.add(values.getOrDefault("sourceCount", 0L));
            movedSeries.add(values.getOrDefault("movedCount", 0L));
            pendingSeries.add(values.getOrDefault("pendingCount", 0L));
        }

        // --- Series Objects ---
        Map<String, Object> sourceObj = new HashMap<>();
        sourceObj.put("name", "Source Logs");
        sourceObj.put("type", "line");
        sourceObj.put("data", sourceSeries);

        Map<String, Object> movedObj = new HashMap<>();
        movedObj.put("name", "Moved Logs");
        movedObj.put("type", "line");
        movedObj.put("data", movedSeries);

        Map<String, Object> pendingObj = new HashMap<>();
        pendingObj.put("name", "Pending Logs");
        pendingObj.put("type", "line");
        pendingObj.put("data", pendingSeries);

        // --- Result Object ---
        Map<String, Object> result = new HashMap<>();
        result.put("columns", List.of("Index", "Source", "Moved", "Pending"));

        Map<String, Object> xAxis = new HashMap<>();
        xAxis.put("data", xAxisData);

        result.put("xAxis", xAxis);
        result.put("series", List.of(sourceObj, movedObj, pendingObj));

        Map<String, Object> response = new HashMap<>();
        response.put("result", result);

        return response;
    }


    public Map<String, Map<String, Long>> trackIndexWiseMovementByAlias(
            long startTime,
            long endTime,
            List<String> sourceAliasList,
            List<String> destinationAliasList,
            String timeField   // "timestamp" or "@timestamp"
    ) throws IOException {

        Map<String, Long> sourceAliasCount = new LinkedHashMap<>();
        Map<String, Long> movedAliasCount  = new LinkedHashMap<>();

        // Init all aliases (guarantee presence in response)
        for (String alias : sourceAliasList) {
            sourceAliasCount.put(alias, 0L);
            movedAliasCount.put(alias, 0L);
        }

        // =====================================================
        // Step 1: Get source counts using COUNT API (no 10k limit)
        // =====================================================
        for (String alias : sourceAliasList) {

            CountRequest countReq = new CountRequest(alias);
            countReq.query(QueryBuilders.rangeQuery(timeField)
                    .gte(startTime)
                    .lte(endTime));

            CountResponse countResp = restHighLevelClient.count(countReq, RequestOptions.DEFAULT);
            sourceAliasCount.put(alias, countResp.getCount());
        }

        // =====================================================
        // Step 2: Read source logids (per alias, paginated)
        // =====================================================
        Map<String, Set<String>> aliasToLogIds = new HashMap<>();

        for (String alias : sourceAliasList) {

            aliasToLogIds.put(alias, new HashSet<>());

            SearchRequest req = new SearchRequest(alias);
            SearchSourceBuilder ssb = new SearchSourceBuilder()
                    .size(10000)
                    .query(QueryBuilders.rangeQuery(timeField)
                            .gte(startTime)
                            .lte(endTime))
                    .fetchSource(new String[]{"logid"}, null);

            req.source(ssb);

            SearchResponse resp = restHighLevelClient.search(req, RequestOptions.DEFAULT);

            for (SearchHit hit : resp.getHits().getHits()) {
                String logid = (String) hit.getSourceAsMap().get("logid");
                if (logid != null) {
                    aliasToLogIds.get(alias).add(logid);
                }
            }
        }

        // =====================================================
        // Step 3: Read destination logids (single merged set)
        // =====================================================
        Set<String> movedLogIds = new HashSet<>();

        SearchRequest destReq = new SearchRequest(destinationAliasList.toArray(new String[0]));
        SearchSourceBuilder destSSB = new SearchSourceBuilder()
                .size(10000)
                .query(QueryBuilders.rangeQuery(timeField)
                        .gte(startTime)
                        .lte(endTime))
                .fetchSource(new String[]{"logid"}, null);

        destReq.source(destSSB);

        SearchResponse destResp = restHighLevelClient.search(destReq, RequestOptions.DEFAULT);

        for (SearchHit hit : destResp.getHits().getHits()) {
            String logid = (String) hit.getSourceAsMap().get("logid");
            if (logid != null) {
                movedLogIds.add(logid);
            }
        }

        // =====================================================
        // Step 4: Correlate movement
        // =====================================================
        for (String alias : aliasToLogIds.keySet()) {
            long moved = aliasToLogIds.get(alias)
                    .stream()
                    .filter(movedLogIds::contains)
                    .count();

            movedAliasCount.put(alias, moved);
        }

        // =====================================================
        // Step 5: Build response
        // =====================================================
        Map<String, Map<String, Long>> result = new LinkedHashMap<>();

        for (String alias : sourceAliasList) {

            long sourceCount = sourceAliasCount.getOrDefault(alias, 0L);
            long movedCount  = movedAliasCount.getOrDefault(alias, 0L);
            long pendingCount = sourceCount - movedCount;

            Map<String, Long> stats = new LinkedHashMap<>();
            stats.put("sourceCount", sourceCount);
            stats.put("movedCount", movedCount);
            stats.put("pendingCount", pendingCount);

            result.put(alias, stats);
        }

        return result;
    }


//    public Map<String, Map<String, Long>> trackIndexWiseMovementByAlias(
//            long startTime,
//            long endTime,
//            List<String> sourceAliasList,
//            List<String> destinationAliasList
//    ) throws IOException {
//
//        // ============================================================
//        // Step 0: Resolve aliases (PHYSICAL -> LIST<ALIAS>)
//        // ============================================================
//        Map<String, List<String>> physicalToSourceAliases = buildPhysicalToAliasesMap(sourceAliasList);
//        Map<String, List<String>> physicalToDestAliases   = buildPhysicalToAliasesMap(destinationAliasList);
//
//        // ============================================================
//        // Step 1: Init counts for ALL source aliases (important)
//        // ============================================================
//        Map<String, Long> sourceAliasCount = new LinkedHashMap<>();
//        Map<String, Long> movedAliasCount  = new LinkedHashMap<>();
//
//        for (String alias : sourceAliasList) {
//            sourceAliasCount.put(alias, 0L);
//            movedAliasCount.put(alias, 0L);
//        }
//
//        // ============================================================
//        // Step 2: Read source docs
//        // ============================================================
//        Map<String, List<String>> logIdToSourceAliases = new HashMap<>();
//
//        SearchRequest sourceReq = new SearchRequest(sourceAliasList.toArray(new String[0]));
//        SearchSourceBuilder sourceSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        sourceReq.source(sourceSSB);
//        SearchResponse sourceResp = restHighLevelClient.search(sourceReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : sourceResp.getHits().getHits()) {
//
//            String logid = (String) hit.getSourceAsMap().get("logid");
//            String physicalIndex = hit.getIndex();
//
//            List<String> aliases = physicalToSourceAliases.get(physicalIndex);
//            if (aliases == null || aliases.isEmpty()) continue;
//
//            for (String alias : aliases) {
//
//                // logid -> aliases (multi-source safe)
//                logIdToSourceAliases
//                        .computeIfAbsent(logid, k -> new ArrayList<>())
//                        .add(alias);
//
//                // count source
//                sourceAliasCount.merge(alias, 1L, Long::sum);
//            }
//        }
//
//        // ============================================================
//        // Step 3: Read destination docs
//        // ============================================================
//        Set<String> movedLogIds = new HashSet<>();
//
//        SearchRequest destReq = new SearchRequest(destinationAliasList.toArray(new String[0]));
//        SearchSourceBuilder destSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        destReq.source(destSSB);
//        SearchResponse destResp = restHighLevelClient.search(destReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : destResp.getHits().getHits()) {
//            String logid = (String) hit.getSourceAsMap().get("logid");
//            movedLogIds.add(logid);
//        }
//
//        // ============================================================
//        // Step 4: Correlate movement
//        // ============================================================
//        for (String logid : movedLogIds) {
//            List<String> srcAliases = logIdToSourceAliases.get(logid);
//            if (srcAliases != null) {
//                for (String alias : srcAliases) {
//                    movedAliasCount.merge(alias, 1L, Long::sum);
//                }
//            }
//        }
//
//        // ============================================================
//        // Step 5: Build FINAL RESPONSE (BASED ON INPUT ALIAS LIST)
//        // ============================================================
//        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
//
//        for (String alias : sourceAliasList) {
//
//            long sourceCount = sourceAliasCount.getOrDefault(alias, 0L);
//            long movedCount  = movedAliasCount.getOrDefault(alias, 0L);
//            long pendingCount = sourceCount - movedCount;
//
//            Map<String, Long> stats = new LinkedHashMap<>();
//            stats.put("sourceCount", sourceCount);
//            stats.put("movedCount", movedCount);
//            stats.put("pendingCount", pendingCount);
//
//            result.put(alias, stats);
//        }
//
//        return result;
//    }
//    private Map<String, List<String>> buildPhysicalToAliasesMap(List<String> aliasList) throws IOException {
//
//        Map<String, List<String>> physicalToAliases = new HashMap<>();
//
//        GetAliasesRequest request = new GetAliasesRequest(aliasList.toArray(new String[0]));
//        GetAliasesResponse response = restHighLevelClient.indices().getAlias(request, RequestOptions.DEFAULT);
//
//        Map<String, Set<AliasMetadata>> aliasMap = response.getAliases();
//
//        for (Map.Entry<String, Set<AliasMetadata>> entry : aliasMap.entrySet()) {
//
//            String physicalIndex = entry.getKey();
//            Set<AliasMetadata> aliases = entry.getValue();
//
//            for (AliasMetadata meta : aliases) {
//                String alias = meta.alias();
//                physicalToAliases
//                        .computeIfAbsent(physicalIndex, k -> new ArrayList<>())
//                        .add(alias);
//            }
//        }
//
//        return physicalToAliases;
//    }


//    public Map<String, Map<String, Long>> trackIndexWiseMovementByAlias(
//            long startTime,
//            long endTime,
//            List<String> sourceAliasList,
//            List<String> destinationAliasList
//    ) throws IOException {
//
//        // ============================================================
//        // Step 0: Resolve alias -> physical index and reverse mapping
//        // ============================================================
//        Map<String, String> physicalToSourceAlias = buildPhysicalToAliasMap(sourceAliasList);
//        Map<String, String> physicalToDestAlias   = buildPhysicalToAliasMap(destinationAliasList);
//
//        // ============================================================
//        // Step 1: Read source docs
//        // ============================================================
//        Map<String, String> logIdToSourceAlias = new HashMap<>();
//        Map<String, Long> sourceAliasCount = new HashMap<>();
//
//        SearchRequest sourceReq = new SearchRequest(sourceAliasList.toArray(new String[0]));
//        SearchSourceBuilder sourceSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp")
//                        .gte(startTime)
//                        .lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        sourceReq.source(sourceSSB);
//
//        SearchResponse sourceResp = restHighLevelClient.search(sourceReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : sourceResp.getHits().getHits()) {
//            Map<String, Object> src = hit.getSourceAsMap();
//            String logid = (String) src.get("logid");
//
//            String physicalIndex = hit.getIndex();
//            String aliasName = physicalToSourceAlias.getOrDefault(physicalIndex, physicalIndex);
//
//            logIdToSourceAlias.put(logid, aliasName);
//            sourceAliasCount.merge(aliasName, 1L, Long::sum);
//        }
//
//        // ============================================================
//        // Step 2: Read destination docs
//        // ============================================================
//        Set<String> movedLogIds = new HashSet<>();
//
//        SearchRequest destReq = new SearchRequest(destinationAliasList.toArray(new String[0]));
//        SearchSourceBuilder destSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp")
//                        .gte(startTime)
//                        .lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        destReq.source(destSSB);
//
//        SearchResponse destResp = restHighLevelClient.search(destReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : destResp.getHits().getHits()) {
//            Map<String, Object> src = hit.getSourceAsMap();
//            String logid = (String) src.get("logid");
//            movedLogIds.add(logid);
//        }
//
//        // ============================================================
//        // Step 3: Correlate by alias
//        // ============================================================
//        Map<String, Long> movedAliasCount = new HashMap<>();
//
//        for (String logid : movedLogIds) {
//            String srcAlias = logIdToSourceAlias.get(logid);
//            if (srcAlias != null) {
//                movedAliasCount.merge(srcAlias, 1L, Long::sum);
//            }
//        }
//
//        // ============================================================
//        // Step 4: Build final result (alias-wise)
//        // ============================================================
//        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
//
//        for (String alias : sourceAliasCount.keySet()) {
//
//            long sourceCount = sourceAliasCount.getOrDefault(alias, 0L);
//            long movedCount  = movedAliasCount.getOrDefault(alias, 0L);
//            long pendingCount = sourceCount - movedCount;
//
//            Map<String, Long> stats = new LinkedHashMap<>();
//            stats.put("sourceCount", sourceCount);
//            stats.put("movedCount", movedCount);
//            stats.put("pendingCount", pendingCount);
//
//            result.put(alias, stats);
//        }
//
//        return result;
//    }

//    public Map<String, Map<String, Long>> trackIndexWiseMovementByAlias(
//            long startTime,
//            long endTime,
//            List<String> sourceAliasList,
//            List<String> destinationAliasList
//    ) throws IOException {
//
//        // ============================================================
//        // Step 0: Resolve aliases
//        // ============================================================
//        Map<String, String> physicalToSourceAlias = buildPhysicalToAliasMap(sourceAliasList);
//        Map<String, String> physicalToDestAlias   = buildPhysicalToAliasMap(destinationAliasList);
//
//        // ============================================================
//        // Step 1: Read source docs
//        // ============================================================
//        Map<String, List<String>> logIdToSourceAliases = new HashMap<>();
//        Map<String, Long> sourceAliasCount = new HashMap<>();
//
//        SearchRequest sourceReq = new SearchRequest(sourceAliasList.toArray(new String[0]));
//        SearchSourceBuilder sourceSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        sourceReq.source(sourceSSB);
//
//        SearchResponse sourceResp = restHighLevelClient.search(sourceReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : sourceResp.getHits().getHits()) {
//
//            String logid = (String) hit.getSourceAsMap().get("logid");
//
//            String physicalIndex = hit.getIndex();
//            String aliasName = physicalToSourceAlias.getOrDefault(physicalIndex, physicalIndex);
//
//            // map logid -> list of source aliases
//            logIdToSourceAliases
//                    .computeIfAbsent(logid, k -> new ArrayList<>())
//                    .add(aliasName);
//
//            // count source docs
//            sourceAliasCount.merge(aliasName, 1L, Long::sum);
//        }
//
//        // ============================================================
//        // Step 2: Read destination docs
//        // ============================================================
//        Set<String> movedLogIds = new HashSet<>();
//
//        SearchRequest destReq = new SearchRequest(destinationAliasList.toArray(new String[0]));
//        SearchSourceBuilder destSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        destReq.source(destSSB);
//
//        SearchResponse destResp = restHighLevelClient.search(destReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : destResp.getHits().getHits()) {
//            String logid = (String) hit.getSourceAsMap().get("logid");
//            movedLogIds.add(logid);
//        }
//
//        // ============================================================
//        // Step 3: Correlate movement (alias-wise)
//        // ============================================================
//        Map<String, Long> movedAliasCount = new HashMap<>();
//
//        for (String logid : movedLogIds) {
//            List<String> srcAliases = logIdToSourceAliases.get(logid);
//            if (srcAliases != null) {
//                for (String alias : srcAliases) {
//                    movedAliasCount.merge(alias, 1L, Long::sum);
//                }
//            }
//        }
//
//        // ============================================================
//        // Step 4: Final result (ALWAYS include all source aliases)
//        // ============================================================
//        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
//
//        for (String alias : sourceAliasCount.keySet()) {
//
//            long sourceCount = sourceAliasCount.getOrDefault(alias, 0L);
//            long movedCount  = movedAliasCount.getOrDefault(alias, 0L);
//            long pendingCount = sourceCount - movedCount;
//
//            Map<String, Long> stats = new LinkedHashMap<>();
//            stats.put("sourceCount", sourceCount);
//            stats.put("movedCount", movedCount);
//            stats.put("pendingCount", pendingCount);
//
//            result.put(alias, stats);
//        }
//
//        return result;
//    }
//
//
//    private Map<String, String> buildPhysicalToAliasMap(List<String> aliasList) throws IOException {
//
//        Map<String, String> physicalToAlias = new HashMap<>();
//
//        GetAliasesRequest request = new GetAliasesRequest(aliasList.toArray(new String[0]));
//        GetAliasesResponse response = restHighLevelClient.indices().getAlias(request, RequestOptions.DEFAULT);
//
//        Map<String, Set<AliasMetadata>> aliasMap = response.getAliases();
//
//        for (Map.Entry<String, Set<AliasMetadata>> entry : aliasMap.entrySet()) {
//            String physicalIndex = entry.getKey();
//            Set<AliasMetadata> aliases = entry.getValue();
//
//            for (AliasMetadata aliasMeta : aliases) {
//                String alias = aliasMeta.alias();
//                physicalToAlias.put(physicalIndex, alias);
//            }
//        }
//
//        return physicalToAlias;
//    }



//    public Map<String, Map<String, Long>> trackIndexWiseMovement(
//            long startTime,
//            long endTime,
//            List<String> sourceIndexList,
//            List<String> destinationIndexList
//    ) throws IOException {
//
//        // -----------------------------
//        // Step 1: Fetch all source docs
//        // -----------------------------
//        Map<String, String> logIdToSourceIndex = new HashMap<>();
//        Map<String, Long> sourceIndexCount = new HashMap<>();
//
//        SearchRequest sourceReq = new SearchRequest(sourceIndexList.toArray(new String[0]));
//        SearchSourceBuilder sourceSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp")
//                        .gte(startTime)
//                        .lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        sourceReq.source(sourceSSB);
//
//        SearchResponse sourceResp = restHighLevelClient.search(sourceReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : sourceResp.getHits().getHits()) {
//            Map<String, Object> src = hit.getSourceAsMap();
//            String logid = (String) src.get("logid");
//            String srcIndex = hit.getIndex();
//
//            logIdToSourceIndex.put(logid, srcIndex);
//            sourceIndexCount.merge(srcIndex, 1L, Long::sum);
//        }
//
//        // -----------------------------
//        // Step 2: Fetch destination docs
//        // -----------------------------
//        Set<String> movedLogIds = new HashSet<>();
//
//        SearchRequest destReq = new SearchRequest(destinationIndexList.toArray(new String[0]));
//        SearchSourceBuilder destSSB = new SearchSourceBuilder()
//                .size(10000)
//                .query(QueryBuilders.rangeQuery("timestamp")
//                        .gte(startTime)
//                        .lte(endTime))
//                .fetchSource(new String[]{"logid"}, null);
//
//        destReq.source(destSSB);
//
//        SearchResponse destResp = restHighLevelClient.search(destReq, RequestOptions.DEFAULT);
//
//        for (SearchHit hit : destResp.getHits().getHits()) {
//            Map<String, Object> src = hit.getSourceAsMap();
//            String logid = (String) src.get("logid");
//            movedLogIds.add(logid);
//        }
//
//        // -----------------------------
//        // Step 3: Build index-wise stats
//        // -----------------------------
//        Map<String, Long> movedCountMap = new HashMap<>();
//
//        for (String logid : movedLogIds) {
//            String srcIndex = logIdToSourceIndex.get(logid);
//            if (srcIndex != null) {
//                movedCountMap.merge(srcIndex, 1L, Long::sum);
//            }
//        }
//
//        // -----------------------------
//        // Step 4: Final result
//        // -----------------------------
//        Map<String, Map<String, Long>> result = new HashMap<>();
//
//        for (String srcIndex : sourceIndexCount.keySet()) {
//
//            long sourceCount = sourceIndexCount.getOrDefault(srcIndex, 0L);
//            long movedCount = movedCountMap.getOrDefault(srcIndex, 0L);
//            long pendingCount = sourceCount - movedCount;
//
//            Map<String, Long> stats = new HashMap<>();
//            stats.put("sourceCount", sourceCount);
//            stats.put("movedCount", movedCount);
//            stats.put("pendingCount", pendingCount);
//
//            result.put(srcIndex, stats);
//        }
//
//        return result;
//    }

    public static Map<String, Object> convertToLineChartResponse(
            Map<String, Map<String, Long>> inputMap
    ) {

        // Ensure sorted by date
        Map<String, Map<String, Long>> sorted =
                new TreeMap<>(inputMap);   // sorts by key (date string)

        List<String> xAxisData = new ArrayList<>();
        List<Long> seriesData = new ArrayList<>();

        for (Map.Entry<String, Map<String, Long>> entry : sorted.entrySet()) {
            String date = entry.getKey();
            Map<String, Long> values = entry.getValue();

            xAxisData.add(date);

            // pick value key (example: "moved" / "count" / "total")
            Long val = values.getOrDefault("moved", 0L);
            seriesData.add(val);
        }

        // series object
        Map<String, Object> seriesObj = new HashMap<>();
        seriesObj.put("name", "Alert Count");
        seriesObj.put("type", "line");
        seriesObj.put("data", seriesData);

        // result object
        Map<String, Object> result = new HashMap<>();
        result.put("columns", List.of("Date", "Alert Count"));

        Map<String, Object> xAxis = new HashMap<>();
        xAxis.put("data", xAxisData);

        result.put("xAxis", xAxis);
        result.put("series", List.of(seriesObj));

        // final response
        Map<String, Object> response = new HashMap<>();
        response.put("result", result);

        return response;
    }


}
