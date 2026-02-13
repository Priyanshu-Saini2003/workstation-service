package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.search.MultiSearchRequest;
import org.elasticsearch.action.search.MultiSearchResponse;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.entity.DomainEntity;
import com.in2it.cats.workstation.entity.MasterSchemaEntity;
import com.in2it.cats.workstation.entity.SubDomainEntity;
import com.in2it.cats.workstation.enums.SystemOverviewEnum;
import com.in2it.cats.workstation.model.CountDocumentsRequestDTO;
import com.in2it.cats.workstation.model.OverviewMetricsDTO;
import com.in2it.cats.workstation.model.OverviewRequestDTO;
import com.in2it.cats.workstation.model.RequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.repository.DomainRepository;
import com.in2it.cats.workstation.repository.MappingOfIndexRepository;
import com.in2it.cats.workstation.repository.MasterSchemaRepository;
import com.in2it.cats.workstation.repository.SubDomainRepository;
import com.in2it.cats.workstation.serviceImpl.SystemOverviewServiceImpl;

@ExtendWith(MockitoExtension.class)
public class SystemOverviewServiceImplTest {
    @InjectMocks
    private SystemOverviewServiceImpl systemOverviewServiceImpl;

    @Mock
    private RestHighLevelClient restHighLevelClient;
    @Mock
    private MappingOfIndexRepository mappingOfIndexRepository;
    @Mock
    private MasterSchemaRepository masterSchemaRepository;
    @Mock
    private DomainRepository domainRepository;
    @Mock
    private SubDomainRepository subDomainRepository;
    @Mock
    private MongoTemplate mongoTemplate;

    @Test
    void testGetTechnologyOverview_ALL() throws Exception {

        OverviewRequestDTO dto = new OverviewRequestDTO();
        dto.setDomain(Constants.ALL);
        dto.setStartTime(1L);
        dto.setEndTime(10L);

        Method getDomainName = SystemOverviewServiceImpl.class.getDeclaredMethod("getDomainName", String.class);
        getDomainName.setAccessible(true);

        getDomainName.invoke(systemOverviewServiceImpl, Constants.ALL);
        ResponseDTO responseDTO = systemOverviewServiceImpl.getTechnologyOverview(dto);

        assertNotNull(responseDTO.isSuccess());
    }
    
    @Test
    void testGetSubDomain() {

        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId("D1");

        lenient().when(domainRepository.findByNameIgnoreCaseNot(anyString())).thenReturn(List.of(domainEntity));

        SubDomainEntity sub1 = new SubDomainEntity();
        sub1.setSubDomainName("SubA");

        SubDomainEntity sub2 = new SubDomainEntity();
        sub2.setSubDomainName("SubB");

        when(subDomainRepository.findByDomainIdIn(any())).thenReturn(Set.of(sub1, sub2));

        Set<String> result = systemOverviewServiceImpl.getsubDomain("Security");

        assertEquals(2, result.size());
        assertTrue(result.contains("SubA"));
        assertTrue(result.contains("SubB"));
    }

    @Test
    void testCountDocuments_emptyAliases() {
        CountDocumentsRequestDTO dto = new CountDocumentsRequestDTO(Set.of(), Set.of("SECURITY"), 1, 2, null, null,"SampleDomain");
        assertEquals(0, systemOverviewServiceImpl.countDocuments(dto));
    }

    @Test
    void testCountDocuments_invalidTime() {
        CountDocumentsRequestDTO dto = new CountDocumentsRequestDTO(Set.of("idx"), Set.of("SECURITY"), 0, 0, null, null, "SampleDomain");
        assertEquals(0, systemOverviewServiceImpl.countDocuments(dto));
    }

    @Test
    void testCountDocuments_alertStatusAndTicket() throws IOException {
       CountResponse response = mock(CountResponse.class);
       when(response.getCount()).thenReturn(7L);
       lenient().when(restHighLevelClient.count(any(CountRequest.class), Mockito.eq(RequestOptions.DEFAULT))).thenReturn(response);
       lenient(). when(response.getCount()).thenReturn(7L);
       lenient(). when(restHighLevelClient.count(any(), any())).thenReturn(response);


        CountDocumentsRequestDTO dto =
                new CountDocumentsRequestDTO(
                        Set.of(Constants.ALERT_SCHEMA_NAME),
                        Set.of("SECURITY"),
                        1,
                        10,
                        Constants.ALERT_STATUS,
                        Constants.TICKET_ID,
                        "SampleDomain"
                );

        assertEquals(7, systemOverviewServiceImpl.countDocuments(dto));
    }
    
    @Test
    void testGetEventsCount() throws Exception {
        long start = 1L, end = 10L;
        String domain = Constants.ALL;
        String currentDomain = "All";

        Method method = SystemOverviewServiceImpl.class
                .getDeclaredMethod("getEventsCount", String.class, long.class, long.class, String.class);
        method.setAccessible(true);

        OverviewMetricsDTO result = (OverviewMetricsDTO) method.invoke(systemOverviewServiceImpl, domain, start, end, currentDomain);

        assertNotNull(result);
        assertEquals(SystemOverviewEnum.TOTAL_EVENTS.getValue(), result.getTitle());
    }
    
    @Test
    void testPrivate_getPreviousWindow() throws Exception {
        Method m =
                SystemOverviewServiceImpl.class.getDeclaredMethod("getPreviousWindow", long.class, long.class);
        m.setAccessible(true);
        long[] result = (long[]) m.invoke(systemOverviewServiceImpl, 10L, 30L);
        assertArrayEquals(new long[]{-10L, 10L}, result);
    }

    @Test
    void testPrivate_calculateNoiseReductionPercentage() throws Exception {
        Method m =
                SystemOverviewServiceImpl.class.getDeclaredMethod(
                        "calculateNoiseReductionPercentage", double.class, double.class);
        m.setAccessible(true);

        Optional<?> empty = (Optional<?>) m.invoke(systemOverviewServiceImpl, 0D, 10D);
        assertTrue(empty.isEmpty());

        Optional<?> value = (Optional<?>) m.invoke(systemOverviewServiceImpl, 100D, 50D);
        assertTrue(value.isPresent());
    }

    @Test
    void testGetTotalAction_success() throws Exception {
        Sum sum = mock(Sum.class);
        when(sum.getValue()).thenReturn(5D);

        Aggregations aggs = mock(Aggregations.class);
        when(aggs.get(anyString())).thenReturn(sum);

        SearchResponse sr = mock(SearchResponse.class);
        when(sr.getAggregations()).thenReturn(aggs);

        MultiSearchResponse.Item item = mock(MultiSearchResponse.Item.class);
        when(item.isFailure()).thenReturn(false);
        when(item.getResponse()).thenReturn(sr);

        MultiSearchResponse response = mock(MultiSearchResponse.class);
        when(response.getResponses()).thenReturn(new MultiSearchResponse.Item[]{item, item});

        when(restHighLevelClient.msearch(any(MultiSearchRequest.class), any()))
                .thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getTotalAction(1, 10));
    }

    @Test
    void testGetNoiseReduction_failureItems() throws Exception {
        MultiSearchResponse.Item item = mock(MultiSearchResponse.Item.class);
       lenient(). when(item.isFailure()).thenReturn(true);

        MultiSearchResponse response = mock(MultiSearchResponse.class);
       lenient(). when(response.getResponses())
                .thenReturn(new MultiSearchResponse.Item[]{item, item, item});

       lenient(). when(restHighLevelClient.msearch(any(), any()))
                .thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getNoiseReduction(10, 20));
    }

    @Test
    void testGetTotalLogsDetails() throws IOException {
        when(mappingOfIndexRepository.findAllFriendlyNames())
                .thenReturn(List.of("logs"));

        CountResponse response = mock(CountResponse.class);
        when(response.getCount()).thenReturn(3L);
        when(restHighLevelClient.count(any(), any())).thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getTotalLogsDetails(1, 10));
    }

    @Test
    void testGetTotalEventsDetails() throws IOException {
        MasterSchemaEntity schema = new MasterSchemaEntity();
        schema.setFriendlyName("event");
        lenient().when(masterSchemaRepository.findAll()).thenReturn(List.of(schema));

        CountResponse response = mock(CountResponse.class);
        when(response.getCount()).thenReturn(4L);
        when(restHighLevelClient.count(any(), any())).thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getTotalEventsDetails(1, 10));
    }

    @Test
    void testGetTotalAlarm() throws IOException {
        CountResponse response = mock(CountResponse.class);
        when(response.getCount()).thenReturn(1L);
        when(restHighLevelClient.count(any(), any())).thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getTotalAlarm(1, 10));
    }

    @Test
    void testGetTotalIncident() throws IOException {
        CountResponse response = mock(CountResponse.class);
        when(response.getCount()).thenReturn(2L);
        when(restHighLevelClient.count(any(), any())).thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getTotalIncident(1, 10));
    }

    @Test
    void testGetOpenIncident() throws IOException {
        CountResponse response = mock(CountResponse.class);
        when(response.getCount()).thenReturn(3L);
        when(restHighLevelClient.count(any(), any())).thenReturn(response);

        assertNotNull(systemOverviewServiceImpl.getOpenIncident(1, 10));
    }
    
    @Test
    void testGetDomains_logMetricNull() throws Exception {

        long start = 1L;
        long end = 10L;

        DomainEntity d1 = new DomainEntity();
        d1.setId("5f47c1c47b7bfc08e0f0c9ea");
        d1.setName(Constants.ALL);

        DomainEntity d2 = new DomainEntity();
        d2.setId("2");
        d2.setName("Network");

        when(domainRepository.findAll()).thenReturn(List.of(d1, d2));
        when(domainRepository.findByNameIgnoreCaseNot(anyString())).thenReturn(List.of(d1));
        
        AggregationResults<Document> aggResults = mock(AggregationResults.class);

        Document doc = new Document();
        doc.put(Constants.FRIENDLY_NAMES, List.of("idx1","idx2"));

        when(aggResults.getUniqueMappedResult()).thenReturn(doc);
        
        when(mongoTemplate.aggregate(
                any(Aggregation.class),
                anyString(),
                eq(Document.class)
        )).thenReturn((AggregationResults) aggResults);

        Method metricsMethod =
                SystemOverviewServiceImpl.class
                        .getDeclaredMethod(
                                "getDomainMetrices",
                                String.class, long.class, long.class, String.class
                        );

        metricsMethod.setAccessible(true);
        metricsMethod.invoke(systemOverviewServiceImpl, Constants.ALL, start, end, "All");

        ResponseDTO response = systemOverviewServiceImpl.getDomains(start, end);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }
    
    @Test
    void testGroupByConnectionName() throws Exception {

        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setIndexes(List.of("index1"));
        requestDTO.setStartTime(1L);
        requestDTO.setEndTime(10L);

        Terms.Bucket bucket = mock(Terms.Bucket.class);
        when(bucket.getKeyAsString()).thenReturn("CONN_A");
        when(bucket.getDocCount()).thenReturn(5L);

        ParsedStringTerms parsedTerms = mock(ParsedStringTerms.class);
        when(parsedTerms.getBuckets()).thenReturn((List) List.of(bucket));

        Aggregations aggregations = mock(Aggregations.class);
        when(aggregations.get(anyString())).thenReturn(parsedTerms);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(), any())).thenReturn(searchResponse);

        Method privateMethod =
                SystemOverviewServiceImpl.class
                        .getDeclaredMethod(
                                "buildBarGraphData",
                                List.class, long.class, long.class
                        );

        privateMethod.setAccessible(true);

        privateMethod.invoke(
                systemOverviewServiceImpl,
                requestDTO.getIndexes(),
                requestDTO.getStartTime(),
                requestDTO.getEndTime()
        );

        ResponseDTO response = systemOverviewServiceImpl.groupByConnectionName(requestDTO);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }


    
    @Test
    void testLogSchemaCompliance() throws Exception {
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setStartTime(1L);
        requestDTO.setEndTime(10L);
        requestDTO.setIndexes(null);

        when(mappingOfIndexRepository.findAllFriendlyNames()).thenReturn(List.of("src1"));
        MasterSchemaEntity schema = new MasterSchemaEntity();
        schema.setFriendlyName("dest1");

        when(masterSchemaRepository.findByFriendlyNameNotIn(any())).thenReturn(List.of(schema));

        CountResponse countResp = mock(CountResponse.class);
        when(countResp.getCount()).thenReturn(5L);
        when(restHighLevelClient.count(any(), any())).thenReturn(countResp);

        SearchHit sourceHit = mock(SearchHit.class);
        when(sourceHit.getSourceAsMap()).thenReturn(Map.of("logid", "L1"));

        SearchHits sourceHits = new SearchHits(
                new SearchHit[]{sourceHit},
                new org.apache.lucene.search.TotalHits(1,
                        org.apache.lucene.search.TotalHits.Relation.EQUAL_TO),
                1f
        );

        SearchResponse sourceSearchResp = mock(SearchResponse.class);
        when(sourceSearchResp.getHits()).thenReturn(sourceHits);

        SearchHit destHit = mock(SearchHit.class);
        when(destHit.getSourceAsMap())
                .thenReturn(Map.of("logid", "L1"));

        SearchHits destHits = new SearchHits(
                new SearchHit[]{destHit},
                new org.apache.lucene.search.TotalHits(1,
                        org.apache.lucene.search.TotalHits.Relation.EQUAL_TO),
                1f
        );

        SearchResponse destSearchResp = mock(SearchResponse.class);
        when(destSearchResp.getHits()).thenReturn(destHits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(sourceSearchResp)
                .thenReturn(destSearchResp);
        
        Method warehouseMethod =
                SystemOverviewServiceImpl.class
                        .getDeclaredMethod("warehouseAliasNames");

        warehouseMethod.setAccessible(true);
        Set<String> aliases =
                (Set<String>) warehouseMethod.invoke(systemOverviewServiceImpl);

        assertEquals(Set.of("dest1"), aliases);

        ResponseDTO response = systemOverviewServiceImpl.logSchemaCompliance(requestDTO);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        Map<String,Object> data = (Map<String,Object>) response.getData();

        assertTrue(data.containsKey("result"));
    }

    
    @Test
    void testConvertToMultiLineChart() {
        Map<String, Map<String, Long>> input = new HashMap<>();

        Map<String, Long> alias1 = new HashMap<>();
        alias1.put("sourceCount", 10L);
        alias1.put("movedCount", 6L);
        alias1.put("pendingCount", 4L);

        Map<String, Long> alias2 = new HashMap<>();
        alias2.put("sourceCount", 5L);

        input.put("indexA", alias1);
        input.put("indexB", alias2);

        Map<String, Object> response = systemOverviewServiceImpl.convertToMultiLineChart(input);

        assertNotNull(response);
        assertTrue(response.containsKey("result"));

        Map<String, Object> result = (Map<String, Object>) response.get("result");

        Map<String, Object> xAxis = (Map<String, Object>) result.get("xAxis");

        List<String> xData = (List<String>) xAxis.get("data");

        assertEquals(List.of("indexA","indexB"), xData);

        List<Map<String,Object>> series = (List<Map<String,Object>>) result.get("series");

        assertEquals(3, series.size());

        List<Long> sourceData = (List<Long>) series.get(0).get("data");
        assertEquals(List.of(10L,5L), sourceData);

        List<Long> movedData = (List<Long>) series.get(1).get("data");
        assertEquals(List.of(6L,0L), movedData);

        List<Long> pendingData = (List<Long>) series.get(2).get("data");
        assertEquals(List.of(4L,0L), pendingData);
    }
    
    @Test
    void testTrackIndexWiseMovementByAlias() throws IOException {

        long start = 1L;
        long end = 10L;

        List<String> sourceAliases = List.of("a1");
        List<String> destAliases = List.of("d1");

        CountResponse countResp = mock(CountResponse.class);
        when(countResp.getCount()).thenReturn(5L);
        when(restHighLevelClient.count(any(), any())) .thenReturn(countResp);

        SearchHit hit1 = mock(SearchHit.class);
        when(hit1.getSourceAsMap()).thenReturn(Map.of("logid","L1"));

        SearchHits hits = new SearchHits(
                new SearchHit[]{hit1},
                new TotalHits(1, TotalHits.Relation.EQUAL_TO),
                1f
        );

        SearchResponse searchResp = mock(SearchResponse.class);
        when(searchResp.getHits()).thenReturn(hits);

        SearchHit destHit = mock(SearchHit.class);
        when(destHit.getSourceAsMap()).thenReturn(Map.of("logid","L1"));

        SearchHits destHits = new SearchHits(
                new SearchHit[]{destHit},
                new TotalHits(1, TotalHits.Relation.EQUAL_TO),
                1f
        );

        SearchResponse destResp = mock(SearchResponse.class);
        when(destResp.getHits()).thenReturn(destHits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(searchResp)
                .thenReturn(destResp);

        Map<String, Map<String, Long>> result =
                systemOverviewServiceImpl.trackIndexWiseMovementByAlias(
                        start, end,
                        sourceAliases,
                        destAliases,
                        "timestamp"
                );

        assertNotNull(result);
        assertTrue(result.containsKey("a1"));

        Map<String, Long> stats = result.get("a1");

        assertEquals(5L, stats.get("sourceCount"));
        assertEquals(1L, stats.get("movedCount"));
        assertEquals(4L, stats.get("pendingCount"));
    }
    
    @Test
    void testConvertToLineChartResponse_normalFlow() {

        Map<String, Map<String, Long>> input = new HashMap<>();

        Map<String, Long> v1 = Map.of("moved", 5L);
        Map<String, Long> v2 = Map.of("moved", 10L);

        input.put("2025-02-02", v2);
        input.put("2025-02-01", v1);

        Map<String, Object> response = systemOverviewServiceImpl.convertToLineChartResponse(input);

        assertNotNull(response);
        assertTrue(response.containsKey("result"));

        Map<String, Object> result = (Map<String, Object>) response.get("result");

        assertEquals(List.of("Date","Alert Count"), result.get("columns"));

        Map<String, Object> xAxis = (Map<String, Object>) result.get("xAxis");

        List<String> dates = (List<String>) xAxis.get("data");

        assertEquals(List.of("2025-02-01","2025-02-02"), dates);

        List<Map<String,Object>> series = (List<Map<String,Object>>) result.get("series");

        Map<String,Object> seriesObj = series.get(0);

        assertEquals("Alert Count", seriesObj.get("name"));
        assertEquals("line", seriesObj.get("type"));
        assertEquals(List.of(5L,10L), seriesObj.get("data"));
    }

    @Test
    void testConvertToLineChartResponse_defaultValueWhenMovedMissing() {

        Map<String, Map<String, Long>> input = new HashMap<>();

        input.put("2025-02-01", Map.of("count", 99L));

        Map<String, Object> response = systemOverviewServiceImpl.convertToLineChartResponse(input);

        Map<String, Object> result = (Map<String, Object>) response.get("result");

        List<Map<String,Object>> series = (List<Map<String,Object>>) result.get("series");

        Map<String,Object> seriesObj = series.get(0);

        List<Long> data = (List<Long>) seriesObj.get("data");

        assertEquals(List.of(0L), data);
    }

}
