package com.in2it.cats.workstation.serviceImpl;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.enums.AlertStatusEnum;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.model.AlertKpiResponseDTO;
import com.in2it.cats.workstation.service.AlertKpiService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AlertKpiServiceImpl implements AlertKpiService {

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    private static final Logger LOG = LogManager.getLogger(WorkStationInsightsServiceImpl.class);

    @Override
    public Map<String, Object> getOperationalEfficiencyKpis(long startTime, long endTime) {

        long timePeriod = endTime - startTime;
        long previousStartTime = startTime - timePeriod;

        String currentStartTime = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
        String currentEndTime = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);
        String previousStartTimeFormatted = LocalDateAndTimeUtils.locatDateAndTime_7(previousStartTime);

        RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                .gte(currentStartTime).lte(currentEndTime);
        RangeQueryBuilder previousTimeRangeQuery = QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                .gte(previousStartTimeFormatted).lte(currentStartTime);

        Map<String, Long> dataCache = preFetchCommonData(currentTimeRangeQuery, previousTimeRangeQuery);

        AlertKpiResponseDTO totalAlertVolumeKpi = getTotalAlertVolumeKpi(dataCache);
        AlertKpiResponseDTO alertToTicketRatioKpi = getAlertToTicketRatioKpi(dataCache);
        AlertKpiResponseDTO ticketResolutionKpi = getTicketResolutionKpi(dataCache);
        AlertKpiResponseDTO criticalUnacknowledgedAlertKpi = getCriticalUnacknowledgedAlertKpi(dataCache);
        AlertKpiResponseDTO actionAlertKpi = getActionAlertKpi(dataCache);

        return Map.of(
                Constants.TITLE,Constants.OPERATIONAL_EFFICIENCY,
                Constants.CHECKED,true,
                Constants.STATS, List.of(totalAlertVolumeKpi, alertToTicketRatioKpi, ticketResolutionKpi, criticalUnacknowledgedAlertKpi, actionAlertKpi)
        );
    }

    @Override
    public Map<String, Object> getAlertQualityAndAccuracyKpis(long startTime, long endTime) {
        long timePeriod = endTime - startTime;
        long previousStartTime = startTime - timePeriod;

        String currentStartTime = LocalDateAndTimeUtils.locatDateAndTime_7(startTime);
        String currentEndTime = LocalDateAndTimeUtils.locatDateAndTime_7(endTime);
        String previousStartTimeFormatted = LocalDateAndTimeUtils.locatDateAndTime_7(previousStartTime);

        RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                .gte(currentStartTime).lte(currentEndTime);
        RangeQueryBuilder previousTimeRangeQuery = QueryBuilders.rangeQuery(Constants.TIMESTAMP)
                .gte(previousStartTimeFormatted).lte(currentStartTime);

        AlertKpiResponseDTO eventToAlertRatioKpi = getEventToAlertRatioKpi(currentTimeRangeQuery,previousTimeRangeQuery);

        return Map.of(
                Constants.TITLE,Constants.ALERT_QUALITY_ACCURACY,
                Constants.CHECKED,true,
                Constants.STATS, List.of(eventToAlertRatioKpi)
        );

    }


    /**
     * Pre-fetches common data to avoid redundant database calls
     * Returns a Map with keys for each data point
     */
    private Map<String, Long> preFetchCommonData(RangeQueryBuilder currentTimeRangeQuery,
                                                 RangeQueryBuilder previousTimeRangeQuery) {
        String indexName = IndicesEnum.ALERTS.getValue();
        Map<String, Long> dataMap = new ConcurrentHashMap<>();


        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                CompletableFuture.supplyAsync(() ->
                                getIndexDocumentCount(indexName, currentTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.CURRENT_TOTAL_ALERT, count)),
                CompletableFuture.supplyAsync(() ->
                                getIndexDocumentCount(indexName, previousTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.PREVIOUS_TOTAL_ALERT, count)),
                CompletableFuture.supplyAsync(() ->
                                getAlertTicketCount(indexName, currentTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.CURRENT_ALERT_TICKET, count)),
                CompletableFuture.supplyAsync(() ->
                                getAlertTicketCount(indexName, previousTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.PREVIOUS_ALERT_TICKET, count)),
                CompletableFuture.supplyAsync(() ->
                                getResolvedTicketCount(indexName, currentTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.CURRENT_RESOLVED_TICKET, count)),
                CompletableFuture.supplyAsync(() ->
                                getResolvedTicketCount(indexName, previousTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.PREVIOUS_RESOLVED_TICKET, count)),
                CompletableFuture.supplyAsync(() ->
                                getCriticalAlertUnacknowledgedCount(indexName, currentTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.CURRENT_CRITICAL_UNACK, count)),
                CompletableFuture.supplyAsync(() ->
                                getCriticalAlertUnacknowledgedCount(indexName, previousTimeRangeQuery))
                        .thenAccept(count -> dataMap.put(Constants.PREVIOUS_CRITICAL_UNACK, count))
        );

        try {
            allFutures.join();
            return dataMap;
        } catch (Exception e) {
            LOG.error("Error pre-fetching KPI data", e);
            dataMap.put(Constants.CURRENT_TOTAL_ALERT, 0L);
            dataMap.put(Constants.PREVIOUS_TOTAL_ALERT, 0L);
            dataMap.put(Constants.CURRENT_ALERT_TICKET, 0L);
            dataMap.put(Constants.PREVIOUS_ALERT_TICKET, 0L);
            dataMap.put(Constants.CURRENT_RESOLVED_TICKET, 0L);
            dataMap.put(Constants.PREVIOUS_RESOLVED_TICKET, 0L);
            dataMap.put(Constants.CURRENT_CRITICAL_UNACK, 0L);
            dataMap.put(Constants.PREVIOUS_CRITICAL_UNACK, 0L);
            return dataMap;
        }
    }
    private AlertKpiResponseDTO getTotalAlertVolumeKpi(Map<String, Long> dataCache) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();
        double percentage = calculatePercentageDifference(
                dataCache.get(Constants.CURRENT_TOTAL_ALERT),
                dataCache.get(Constants.PREVIOUS_TOTAL_ALERT)
        );

        response.setTotal(String.valueOf(dataCache.get(Constants.CURRENT_TOTAL_ALERT)));
        response.setChecked(true);
        response.setTitle(Constants.TOTAL_ALERT_VOLUME);
        response.setTrendType(percentage < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentage)));

        return response;
    }

    private AlertKpiResponseDTO getAlertToTicketRatioKpi(Map<String, Long> dataCache) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();

        double currentRatio = calculateRatioValue(
                dataCache.get(Constants.CURRENT_TOTAL_ALERT),
                dataCache.get(Constants.CURRENT_ALERT_TICKET));
        double previousRatio = calculateRatioValue(
                dataCache.get(Constants.PREVIOUS_TOTAL_ALERT),
                dataCache.get(Constants.PREVIOUS_ALERT_TICKET));

        double percentage = calculatePercentageDifference(currentRatio, previousRatio);
        String formattedRatio = calculateRatio(
                dataCache.get(Constants.CURRENT_TOTAL_ALERT),
                dataCache.get(Constants.CURRENT_ALERT_TICKET));

        response.setTotal(formattedRatio);
        response.setChecked(true);
        response.setTitle(Constants.ALERT_TO_TICKET_RATIO);
        response.setTrendType(percentage < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentage)));

        return response;
    }
    private AlertKpiResponseDTO getTicketResolutionKpi(Map<String, Long> dataCache) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();

        double currentResolvedPercentage = calculatePercentage(
                dataCache.get(Constants.CURRENT_RESOLVED_TICKET),
                dataCache.get(Constants.CURRENT_ALERT_TICKET));
        double previousResolvedPercentage = calculatePercentage(
                dataCache.get(Constants.PREVIOUS_RESOLVED_TICKET),
                dataCache.get(Constants.PREVIOUS_ALERT_TICKET));

        double percentageDiff = calculatePercentageDifference(currentResolvedPercentage, previousResolvedPercentage);

        response.setTotal(formatPercentage(currentResolvedPercentage));
        response.setChecked(true);
        response.setTitle(Constants.TICKET_RESOLUTION);
        response.setTrendType(percentageDiff < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentageDiff)));

        return response;
    }
    private AlertKpiResponseDTO getCriticalUnacknowledgedAlertKpi(Map<String, Long> dataCache) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();

        double percentage = calculatePercentageDifference(
                dataCache.get(Constants.CURRENT_CRITICAL_UNACK),
                dataCache.get(Constants.PREVIOUS_CRITICAL_UNACK)
        );

        response.setTotal(String.valueOf(dataCache.get(Constants.CURRENT_CRITICAL_UNACK)));
        response.setChecked(true);
        response.setTitle(Constants.CRITICAL_ALERTS_UNACKNOWLEDGED);
        response.setTrendType(percentage < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentage)));

        return response;
    }
    private AlertKpiResponseDTO getActionAlertKpi(Map<String, Long> dataCache) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();

        double currentActionedPercentage = calculatePercentage(
                dataCache.get(Constants.CURRENT_ALERT_TICKET),
                dataCache.get(Constants.CURRENT_TOTAL_ALERT));
        double previousActionedPercentage = calculatePercentage(
                dataCache.get(Constants.PREVIOUS_ALERT_TICKET),
                dataCache.get(Constants.PREVIOUS_TOTAL_ALERT));

        double percentageDiff = calculatePercentageDifference(currentActionedPercentage, previousActionedPercentage);

        response.setTotal(formatPercentage(currentActionedPercentage));
        response.setChecked(true);
        response.setTitle(Constants.ACTIONED_ALERT);
        response.setTrendType(percentageDiff < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentageDiff)));

        return response;
    }


    private double calculatePercentageDifference(double currentValue, double previousValue) {
        if (previousValue == 0) return currentValue == 0 ? 0 : 100.0;
        return ((currentValue - previousValue) / previousValue) * 100;
    }

    private double calculatePercentage(double numerator, double denominator) {
        if (denominator == 0) return 0.0;
        return (numerator / denominator) * 100;
    }

    private double calculateRatioValue(long a, long b) {
        if (b == 0) return a;
        return (double) a / b;
    }

    public String formatPercentage(double value) {
        return new DecimalFormat(Constants.DECIMAL_FORMAT).format(value) + Constants.PERCENTILE;
    }


    public long getIndexDocumentCount(String indexName, QueryBuilder queryBuilder) {
        try {
            CountRequest countRequest = new CountRequest(indexName);
            countRequest.query(queryBuilder);
            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return countResponse.getCount();
        } catch (Exception e) {
            LOG.error("Error getting document count for index: {}", indexName, e);
            return 0;
        }
    }

    public long getAlertTicketCount(String indexName, QueryBuilder originalQuery) {
        try {
            BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery()
                    .must(originalQuery)
                    .must(QueryBuilders.existsQuery(Constants.ALERT_ID));

            CountRequest countRequest = new CountRequest(indexName);
            countRequest.query(combinedQuery);
            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return countResponse.getCount();
        } catch (Exception e) {
            LOG.error("Error getting alert ticket count for index: {}", indexName, e);
            return 0;
        }
    }

    public long getResolvedTicketCount(String indexName, QueryBuilder timeRangeQuery) {
        try {
            BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery()
                    .must(timeRangeQuery)
                    .must(QueryBuilders.existsQuery(Constants.TICKET_ID))
                    .must(QueryBuilders.matchQuery(Constants.ALERT_STATUS, AlertStatusEnum.RESOLVED.getValue()));

            CountRequest countRequest = new CountRequest(indexName);
            countRequest.query(combinedQuery);
            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return countResponse.getCount();
        } catch (Exception e) {
            LOG.error("Error getting resolved ticket count for index: {}", indexName, e);
            return 0;
        }
    }

    public long getCriticalAlertUnacknowledgedCount(String indexName, QueryBuilder timeRangeQuery) {
        try {
            BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery()
                    .must(timeRangeQuery)
                    .must(QueryBuilders.matchQuery(Constants.ALERT_STATUS, AlertStatusEnum.NEW.getValue()))
                    .must(QueryBuilders.matchQuery(Constants.SEVERITY, Constants.CRITICAL));

            CountRequest countRequest = new CountRequest(indexName);
            countRequest.query(combinedQuery);
            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return countResponse.getCount();
        } catch (Exception e) {
            LOG.error("Error getting critical unacknowledged alert count for index: {}", indexName, e);
            return 0;
        }
    }

    public String calculateRatio(long a, long b) {
        if (a == 0 && b == 0) return "0:0";
        if (b == 0) return a + ":0";
        if (a == 0) return "0:" + b;

        long gcd = getGCD(a, b);
        return (a / gcd) + ":" + (b / gcd);
    }

    private long getGCD(long a, long b) {
        if (b == 0) return a;
        return getGCD(b, a % b);
    }

    private AlertKpiResponseDTO getEventToAlertRatioKpi(QueryBuilder currentTimeRangeQuery,QueryBuilder previousTimeRangeQuery) {
        AlertKpiResponseDTO response = new AlertKpiResponseDTO();

        String alertIndexName = IndicesEnum.ALERTS.getValue();
        String eventIndexName = IndicesEnum.EVENTS.getValue();

        CompletableFuture<Long> currentTotalAlertFuture = CompletableFuture.supplyAsync(() ->
                getIndexDocumentCount(alertIndexName, currentTimeRangeQuery));
        CompletableFuture<Long> previousTotalAlertFuture = CompletableFuture.supplyAsync(() ->
                getIndexDocumentCount(alertIndexName, previousTimeRangeQuery));

        CompletableFuture<Long> currentTotalEventFuture = CompletableFuture.supplyAsync(() ->
                getIndexDocumentCount(eventIndexName, currentTimeRangeQuery));
        CompletableFuture<Long> previousTotalEventFuture = CompletableFuture.supplyAsync(() ->
                getIndexDocumentCount(eventIndexName, previousTimeRangeQuery));

        long currentTotalAlertCount = 0;
        long previousTotalAlertCount = 0;
        long currentTotalEventCount = 0;
        long previousTotalEventCount = 0;
        try {

            CompletableFuture.allOf(currentTotalAlertFuture, previousTotalAlertFuture,
                    currentTotalEventFuture, previousTotalEventFuture).join();

            currentTotalAlertCount = currentTotalAlertFuture.get();
            previousTotalAlertCount =previousTotalAlertFuture.get();
            currentTotalEventCount = currentTotalEventFuture.get();
            previousTotalEventCount = previousTotalEventFuture.get();

        } catch (Exception e) {
            LOG.error("Error pre-fetching KPI data for alerts", e);

        }


        double currentRatio = calculateRatioValue(currentTotalEventCount,currentTotalAlertCount);
        double previousRatio = calculateRatioValue(previousTotalEventCount, previousTotalAlertCount);

        double percentage = calculatePercentageDifference(currentRatio, previousRatio);
        String formattedRatio = calculateRatio(currentTotalEventCount, currentTotalAlertCount);

        response.setTotal(formattedRatio);
        response.setChecked(true);
        response.setTitle(Constants.EVENT_TO_ALERT_RATIO);
        response.setTrendType(percentage < 0 ? Constants.DOWN : Constants.UP);
        response.setTrend(formatPercentage(Math.abs(percentage)));

        return response;
    }


}