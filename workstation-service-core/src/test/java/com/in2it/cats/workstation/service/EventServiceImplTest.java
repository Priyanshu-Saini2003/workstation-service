package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.lucene.queryparser.xml.builders.BooleanQueryBuilder;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite;
import org.elasticsearch.search.aggregations.bucket.filter.Filters;
import org.elasticsearch.search.aggregations.bucket.global.ParsedGlobal;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ParsedCardinality;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.service.ParserService;
import com.in2it.cats.workstation.entity.CustomViewEntity;
import com.in2it.cats.workstation.entity.CustomViewEntity.Duration;
import com.in2it.cats.workstation.entity.EventClassificationEntity;
import com.in2it.cats.workstation.entity.EventClassificationEntity.BuilderMode;
import com.in2it.cats.workstation.entity.EventQueryEntity;
import com.in2it.cats.workstation.entity.IserveCiDetailsMappingEntity;
import com.in2it.cats.workstation.model.CustomViewDTO;
import com.in2it.cats.workstation.model.DataWareHouseDTO;
import com.in2it.cats.workstation.model.EventGraphDTO;
import com.in2it.cats.workstation.model.EventHeaderDataDTO;
import com.in2it.cats.workstation.model.EventLogRequestDTO;
import com.in2it.cats.workstation.model.EventRequestDTO;
import com.in2it.cats.workstation.model.GroupedHeaderFieldResponseDTO;
import com.in2it.cats.workstation.model.LogDashboardRequestDTO;
import com.in2it.cats.workstation.model.PieChartSpecificDTO;
import com.in2it.cats.workstation.model.QueryDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.repository.CustomViewRespository;
import com.in2it.cats.workstation.repository.EventClassificationRepository;
import com.in2it.cats.workstation.repository.EventQueryRepository;
import com.in2it.cats.workstation.repository.IserveCiDetailsMappingRepository;
import com.in2it.cats.workstation.serviceImpl.EventServiceImpl;

@ExtendWith(MockitoExtension.class)
public class EventServiceImplTest {
	@Spy
	@InjectMocks
	private EventServiceImpl eventServiceImpl;
	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private IndicesClient indicesClient;
	@Mock
	private ParserService parserService;
	@Mock
	private EventQueryRepository eventQueryRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private CustomViewRespository customViewRespository;
	@Mock
	private EventClassificationRepository eventClassificationRepository;
	@Mock
	private IserveCiDetailsMappingRepository iserveCiDetailsMappingRepository;
	@Mock
	private SystemOverviewService systemOverviewService;
	@Test
	void testGetClassificationOverview_Success() throws Exception {

		String eventId = "EVT-123";
		String schemaName = "test-schema";

		GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
		Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
		aliasMap.put("index_1", new HashSet<>());

		when(restHighLevelClient.indices()).thenReturn(indicesClient);
		when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(aliasResponse);
		when(aliasResponse.getAliases()).thenReturn(aliasMap);

		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> source = new HashMap<>();
		source.put("eventId_CF", eventId);
		source.put("message", "sample event");

		when(hit.getSourceAsMap()).thenReturn(source);

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = eventServiceImpl.getClassificationOverview(eventId, schemaName);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertEquals(1, ((List<?>) response.getData()).size());
	}

	@Test
	void testGetEventData_Success() throws Exception {

		EventRequestDTO dto = new EventRequestDTO();
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());
		dto.setIndices(Set.of("schema_1"));
		dto.setQuery("level:error");
		dto.setHeaders(Map.of("host", Set.of("server1")));
		dto.setInterval(5);

		QueryBuilder mockQuery = QueryBuilders.matchAllQuery();
	lenient().when(parserService.queryStringParser(anyString())).thenReturn(mockQuery);

		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> source = new HashMap<>();
		source.put("message", "event log");
		source.put("timestamp", Instant.now().toString());
		lenient().when(hit.getSourceAsMap()).thenReturn(source);

		SearchHits hits = mock(SearchHits.class);
		lenient().when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		lenient().when(hits.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));

		SearchResponse searchResponse = mock(SearchResponse.class);
		lenient().when(searchResponse.getHits()).thenReturn(hits);

		lenient().when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, List<Map<String, Object>>> extracted = new HashMap<>();
		extracted.put("rows", List.of(Map.of("message", "event log")));

		lenient(). doReturn(extracted).when(eventServiceImpl).extractDataFromSearchResponse(any());

		doReturn(new ResponseDTO(true, Map.of(), null)).when(eventServiceImpl)
				.classifiedAndUnClassifiedPercentage(any());

		doReturn(new ResponseDTO(true, Map.of(), null)).when(eventServiceImpl).eventGraphRepresentation(any(), any());

		doReturn(new ResponseDTO(true, Map.of(), null)).when(eventServiceImpl).eventToAlertFunnel(any());

		doReturn(Map.of()).when(eventServiceImpl).sourceBreakdown(any());
		doReturn(Map.of()).when(eventServiceImpl).eventVolumeTrends(any(), any());

		Map<String, Object> response = eventServiceImpl.getEventData("room1", dto);

//		assertNotNull(response);
//		assertEquals(1L, response.get("total_count"));
//		assertTrue(((List<?>) response.get("rows")).size() > 0);
	}

	@Test
	void testExtractDataFromSearchResponse() {

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);
		SearchHit hit = mock(SearchHit.class);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("schemaName", "testSchema");
		sourceMap.put("timestamp", "2024-01-20T10:15:30");
		sourceMap.put("message", "Test log message");

		when(hit.getSourceAsMap()).thenReturn(sourceMap);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });
		when(searchResponse.getHits()).thenReturn(searchHits);

		Map<String, List<Map<String, Object>>> result = eventServiceImpl.extractDataFromSearchResponse(searchResponse);

		assertNotNull(result);
		assertTrue(result.containsKey("rows"));

		List<Map<String, Object>> rows = result.get("rows");
		assertEquals(1, rows.size());

		Map<String, Object> row = rows.get(0);

		assertEquals("TESTSCHEMA", row.get("indexName"));
		assertEquals("Test log message", row.get("message"));
		assertTrue(row.containsKey("timestamp"));
	}

	@Test
	void testClassifiedAndUnClassifiedPercentage_Success() throws Exception {

		PieChartSpecificDTO dto = new PieChartSpecificDTO();
		dto.setDateWarehouseIndexNames(List.of("schema1"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());

		SearchResponse searchResponse = mock(SearchResponse.class);
		Aggregations aggregations = mock(Aggregations.class);
		Filters filters = mock(Filters.class);

		Filters.Bucket classifiedBucket = mock(Filters.Bucket.class);
		Filters.Bucket unclassifiedBucket = mock(Filters.Bucket.class);

		when(classifiedBucket.getDocCount()).thenReturn(80L);
		when(unclassifiedBucket.getDocCount()).thenReturn(20L);

		when(filters.getBucketByKey("classified")).thenReturn(classifiedBucket);
		when(filters.getBucketByKey("unclassified")).thenReturn(unclassifiedBucket);

		when(aggregations.get("classificationAgg")).thenReturn(filters);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = eventServiceImpl.classifiedAndUnClassifiedPercentage(dto);

		assertTrue(response.isSuccess());

		List<Map<String, Object>> data = (List<Map<String, Object>>) response.getData();

		assertEquals(2, data.size());
		assertEquals("Classified", data.get(0).get("category"));
		assertEquals(80.0, data.get(0).get("value"));

		assertEquals("Unclassified", data.get(1).get("category"));
		assertEquals(20.0, data.get(1).get("value"));
	}

	@Test
	void testEventGraphRepresentation_Success() throws Exception {

		PieChartSpecificDTO dto = new PieChartSpecificDTO();
		dto.setDateWarehouseIndexNames(List.of("SCHEMA1"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());

		Integer interval = 60;

		List<EventGraphDTO> mockResult = new ArrayList<>();
		EventGraphDTO graphDTO = new EventGraphDTO();
		graphDTO.setTimestamp(1800000);

		mockResult.add(graphDTO);

		ResponseDTO response = eventServiceImpl.eventGraphRepresentation(dto, interval);
		assertNotNull(response);

	}

	@Test
	void testEventToAlertFunnel_Success() throws Exception {

		PieChartSpecificDTO dto = new PieChartSpecificDTO();
		dto.setDateWarehouseIndexNames(List.of("SCHEMA1"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());

		SearchResponse alertedResponse = mock(SearchResponse.class);
		SearchHits alertedHits = mock(SearchHits.class);
		when(alertedResponse.getHits()).thenReturn(alertedHits);
		when(alertedHits.getTotalHits()).thenReturn(new TotalHits(100, TotalHits.Relation.EQUAL_TO));

		SearchResponse ticketedResponse = mock(SearchResponse.class);
		SearchHits ticketedHits = mock(SearchHits.class);
		when(ticketedResponse.getHits()).thenReturn(ticketedHits);
		when(ticketedHits.getTotalHits()).thenReturn(new TotalHits(40, TotalHits.Relation.EQUAL_TO));

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(alertedResponse).thenReturn(ticketedResponse);

		ResponseDTO response = eventServiceImpl.eventToAlertFunnel(dto);

//		assertNotNull(response);
//		assertTrue(response.isSuccess());

		List<Map<String, Object>> data = (List<Map<String, Object>>) response.getData();
//		assertNotNull(data);
//		assertEquals(3, data.size());
	}

	@Test
	void testSourceBreakdown_Success() throws Exception {

		PieChartSpecificDTO dto = new PieChartSpecificDTO();
		dto.setDateWarehouseIndexNames(List.of("SCHEMA1"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());

		Terms.Bucket bucket1 = mock(Terms.Bucket.class);
		when(bucket1.getKeyAsString()).thenReturn("connA");
		when(bucket1.getDocCount()).thenReturn(70L);

		Terms.Bucket bucket2 = mock(Terms.Bucket.class);
		when(bucket2.getKeyAsString()).thenReturn("connB");
		when(bucket2.getDocCount()).thenReturn(30L);

		Terms termsAgg = mock(Terms.class);
		when(termsAgg.getBuckets()).thenReturn((List) List.of(bucket1, bucket2));

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("by_connectionName")).thenReturn(termsAgg);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, Object> response = eventServiceImpl.sourceBreakdown(dto);

		assertNotNull(response);
		assertTrue(response.containsKey("data"));

		List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

		assertEquals(2, data.size());

		assertEquals("connA", data.get(0).get("category"));
		assertEquals(70L, data.get(0).get("value"));
		assertEquals(70.0, data.get(0).get("percentage"));

		assertEquals("connB", data.get(1).get("category"));
		assertEquals(30L, data.get(1).get("value"));
		assertEquals(30.0, data.get(1).get("percentage"));
	}

	@Test
	void testEventVolumeTrends_Success() throws Exception {

		PieChartSpecificDTO dto = new PieChartSpecificDTO();
		dto.setDateWarehouseIndexNames(List.of("schema1"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());

		Histogram.Bucket bucket1 = mock(Histogram.Bucket.class);
		ZonedDateTime time1 = ZonedDateTime.now().minusMinutes(2);
		when(bucket1.getKey()).thenReturn(time1);
		when(bucket1.getDocCount()).thenReturn(50L);

		Histogram.Bucket bucket2 = mock(Histogram.Bucket.class);
		ZonedDateTime time2 = ZonedDateTime.now().minusMinutes(1);
		when(bucket2.getKey()).thenReturn(time2);
		when(bucket2.getDocCount()).thenReturn(100L);

		Histogram histogram = mock(Histogram.class);
		when(histogram.getBuckets()).thenReturn((List) List.of(bucket1, bucket2));

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("events_over_time")).thenReturn(histogram);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, Object> response = eventServiceImpl.eventVolumeTrends(dto, 10);

		assertNotNull(response);
		assertTrue(response.containsKey("data"));

		List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

		assertEquals(2, data.size());

		assertEquals(50L, data.get(0).get("value"));
		assertEquals(100L, data.get(1).get("value"));

		assertTrue(data.get(0).containsKey("timestamp"));
		assertTrue(data.get(1).containsKey("timestamp"));
	}

	@Test
	void testSaveQuery() {
		QueryDTO query = new QueryDTO();
		query.setName("name");
		ResponseDTO responseDTO = eventServiceImpl.saveQuery(query);
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testIsUniqueQueryName() {
		String query = "q1";
		ResponseDTO responseDTO = eventServiceImpl.isUniqueQueryName(query);
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testGetAllQuery() {

		EventQueryEntity entity = new EventQueryEntity();
		QueryDTO dto = new QueryDTO();

		when(eventQueryRepository.findAll()).thenReturn(List.of(entity));
		when(mapper.map(any(EventQueryEntity.class), eq(QueryDTO.class))).thenReturn(dto);

		ResponseDTO responseDTO = eventServiceImpl.getAllQuery();

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());

		List<QueryDTO> data = (List<QueryDTO>) responseDTO.getData();
		assertEquals(1, data.size());
	}

	@Test
	void testGetSimilarEvents_Success() throws Exception {

		String eventId = "EVT-123";
		int page = 0;
		int size = 10;

		SearchHit grpHit = mock(SearchHit.class);
		Map<String, Object> grpSource = new HashMap<>();
		grpSource.put("groupId", "GRP-001");

		when(grpHit.getSourceAsMap()).thenReturn(grpSource);

		SearchHits grpHits = mock(SearchHits.class);
		when(grpHits.getHits()).thenReturn(new SearchHit[] { grpHit });

		SearchResponse grpResponse = mock(SearchResponse.class);
		when(grpResponse.getHits()).thenReturn(grpHits);

		SearchHit eventHit = mock(SearchHit.class);
		Map<String, Object> eventSource = new HashMap<>();
		eventSource.put("eventId", "EVT-999");
		eventSource.put("groupId", "GRP-001");

		when(eventHit.getSourceAsMap()).thenReturn(eventSource);

		SearchHits similarHits = mock(SearchHits.class);
		when(similarHits.getHits()).thenReturn(new SearchHit[] { eventHit });
		TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
		when(similarHits.getTotalHits()).thenReturn(totalHits);

		SearchResponse similarResponse = mock(SearchResponse.class);
		when(similarResponse.getHits()).thenReturn(similarHits);
		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(grpResponse)
				.thenReturn(similarResponse);

		List<Map<String, Object>> mockResults = List.of(eventSource);

		ResponseDTO response = eventServiceImpl.getSimilarEvents(eventId, page, size);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertTrue(data.containsKey(Constants.SIMILAR_EVENTS));
		assertTrue(data.containsKey(Constants.TOTAL_COUNT));

		assertEquals(1L, data.get(Constants.TOTAL_COUNT));
	}

	@Test
	void testSaveAndUpdateCustomView_UpdateExisting() {

		CustomViewDTO dto = new CustomViewDTO();
		dto.setId("id");

		CustomViewEntity existing = new CustomViewEntity();
		existing.setId("id2");

		when(customViewRespository.findById("id")).thenReturn(Optional.of(existing));
		when(customViewRespository.save(any())).thenReturn(existing);

		ResponseDTO response = eventServiceImpl.saveAndUpdateCustomView(dto);

		assertTrue(response.isSuccess());
		verify(customViewRespository).save(existing);
	}

	@Test
	void testGetEventHeaderWithCount_Success() throws Exception {

		IndicesClient indicesClient = mock(IndicesClient.class);
		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
		Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
		aliasMap.put("socket_event_index_001", new HashSet<>());
		when(aliasResponse.getAliases()).thenReturn(aliasMap);
		when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(aliasResponse);

		GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
		MappingMetadata mappingMetadata = mock(MappingMetadata.class);

		Map<String, Object> properties = new HashMap<>();
		properties.put("device.name", Map.of("type", "keyword"));
		properties.put("event.severity", Map.of("type", "keyword"));

		Map<String, Object> mappingSource = new HashMap<>();
		mappingSource.put("properties", properties);

		when(mappingMetadata.getSourceAsMap()).thenReturn(mappingSource);

		Map<String, MappingMetadata> mappings = new HashMap<>();
		mappings.put("socket_event_index_001", mappingMetadata);
		when(mappingsResponse.mappings()).thenReturn(mappings);

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mappingsResponse);

		ParsedCardinality deviceAgg = mock(ParsedCardinality.class);
		when(deviceAgg.getValue()).thenReturn(10L);

		ParsedCardinality severityAgg = mock(ParsedCardinality.class);
		when(severityAgg.getValue()).thenReturn(5L);

		Aggregations innerAggs = mock(Aggregations.class);
		when(innerAggs.get("device.name_cardinality")).thenReturn(deviceAgg);
		when(innerAggs.get("event.severity_cardinality")).thenReturn(severityAgg);

		ParsedGlobal parsedGlobal = mock(ParsedGlobal.class);
		when(parsedGlobal.getAggregations()).thenReturn(innerAggs);

		Aggregations outerAggs = mock(Aggregations.class);
		when(outerAggs.get("all_docs")).thenReturn(parsedGlobal);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(outerAggs);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = eventServiceImpl.getEventHeaderWithCount();

		assertNotNull(response);
		assertTrue(response.isSuccess());

		GroupedHeaderFieldResponseDTO grouped = (GroupedHeaderFieldResponseDTO) response.getData();

		assertNotNull(grouped);
		assertTrue(grouped.getDeviceInformation().size() + grouped.getClassification().size()
				+ grouped.getEventMetadata().size() > 0);
	}

	@Test
	void testGetEventHeaderWithData_Success() throws Exception {

		EventHeaderDataDTO dto = new EventHeaderDataDTO();
		dto.setSchemaName(List.of("socket_event_index"));
		dto.setHeaderName("device.name");
		dto.setSearchValue("router");
		dto.setSearchAfter(null);

		ParsedComposite composite = mock(ParsedComposite.class);

		CompositeAggregation.Bucket bucket = mock(CompositeAggregation.Bucket.class);
		Map<String, Object> keyMap = new HashMap<>();
		keyMap.put("header_field", "Router-01");
		when(bucket.getKey()).thenReturn(keyMap);

		when(composite.getBuckets()).thenReturn((List) List.of(bucket));

		Map<String, Object> afterKey = new HashMap<>();
		afterKey.put("header_field", "Router-01");
		when(composite.afterKey()).thenReturn(afterKey);

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("distinct_values")).thenReturn(composite);

		SearchResponse response = mock(SearchResponse.class);
		when(response.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(response);

		ResponseDTO result = eventServiceImpl.getEventHeaderWithData(dto);

		assertNotNull(result);
		assertTrue(result.isSuccess());

		Map<String, Object> data = (Map<String, Object>) result.getData();

		assertTrue(data.containsKey(Constants.HEADERS_VALUES));
		assertTrue(data.containsKey("next_search_after"));

		List<String> values = (List<String>) data.get(Constants.HEADERS_VALUES);
		assertEquals(1, values.size());
		assertEquals("Router-01", values.get(0));
	}

	@Test
	void testGetCustomView_Found() {

		CustomViewEntity entity = new CustomViewEntity();
		entity.setId("CV-001");
		entity.setViewName("My View");

		when(customViewRespository.findById("CV-001")).thenReturn(Optional.of(entity));

		ResponseDTO response = eventServiceImpl.getCustomView("CV-001");

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
	}

	@Test
	void testGetCustomView_NotFound() {

		when(customViewRespository.findById("CV-404")).thenReturn(Optional.empty());

		ResponseDTO response = eventServiceImpl.getCustomView("CV-404");

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertTrue(((List<?>) response.getData()).isEmpty());
	}

	@Test
	void testGetCustomViewDropDown_Success() {

		CustomViewEntity entity = new CustomViewEntity();
		entity.setId("CV-001");
		entity.setViewName("Main View");

		when(customViewRespository.findAll()).thenReturn(List.of(entity));

		ResponseDTO response = eventServiceImpl.getCustomViewDropDown();

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<Map<String, String>> data = (List<Map<String, String>>) response.getData();
		assertEquals(1, data.size());
		assertEquals("Main View", data.get(0).get("viewName"));
	}

	@Test
	void testGetCustomViewDropDown_Empty() {

		when(customViewRespository.findAll()).thenReturn(List.of());

		ResponseDTO response = eventServiceImpl.getCustomViewDropDown();

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertTrue(((List<?>) response.getData()).isEmpty());
	}

	@Test
	void testValidateViewName_Exists() {

		when(customViewRespository.existsByViewName("My View")).thenReturn(true);

		ResponseDTO response = eventServiceImpl.validateViewName("My View");

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertEquals(true, response.getData());
	}

	@Test
	void testMapEntityToDto() throws Exception {
		CustomViewDTO dto = new CustomViewDTO();
		CustomViewDTO.FilteredOptions cFilteredOptions = new CustomViewDTO.FilteredOptions();
		cFilteredOptions.setFilterEndTime(180000);
		dto.setDuration(new CustomViewDTO.Duration());
		dto.setFilteredOptions(cFilteredOptions);
		dto.setSelectedDataWarehouse(List.of(new CustomViewDTO.DataWarehouse()));
		Method method = EventServiceImpl.class.getDeclaredMethod("mapDtoToEntity", CustomViewDTO.class,
				CustomViewEntity.class);
		method.setAccessible(true);
		method.invoke(eventServiceImpl, dto, new CustomViewEntity());
	}

	@Test
	void testGetTrueBucketCount_termsIsNull() throws Exception {

		Method method = EventServiceImpl.class.getDeclaredMethod("getTrueBucketCount", Terms.class);
		method.setAccessible(true);

		long result = (long) method.invoke(eventServiceImpl, (Object) null);

		assertEquals(0L, result);
	}

	@Test
	void testGetTrueBucketCount_onlyTrueBoolean() throws Exception {

		Terms.Bucket bucket1 = mock(Terms.Bucket.class);
		when(bucket1.getKey()).thenReturn(Boolean.TRUE);
		when(bucket1.getDocCount()).thenReturn(10L);

		Terms.Bucket bucket2 = mock(Terms.Bucket.class);
		when(bucket2.getKey()).thenReturn(Boolean.FALSE);
		lenient().when(bucket2.getDocCount()).thenReturn(5L);

		Terms terms = mock(Terms.class);
		when(terms.getBuckets()).thenReturn((List) List.of(bucket1, bucket2));

		Method method = EventServiceImpl.class.getDeclaredMethod("getTrueBucketCount", Terms.class);
		method.setAccessible(true);

		long result = (long) method.invoke(eventServiceImpl, terms);

		assertEquals(10L, result);
	}

	@Test
	void testGetTrueBucketCount_trueStringKey() throws Exception {

		Terms.Bucket bucket1 = mock(Terms.Bucket.class);
		when(bucket1.getKey()).thenReturn("true");
		when(bucket1.getDocCount()).thenReturn(7L);

		Terms.Bucket bucket2 = mock(Terms.Bucket.class);
		when(bucket2.getKey()).thenReturn("false");
		lenient().when(bucket2.getDocCount()).thenReturn(3L);

		Terms terms = mock(Terms.class);
		when(terms.getBuckets()).thenReturn((List) List.of(bucket1, bucket2));

		Method method = EventServiceImpl.class.getDeclaredMethod("getTrueBucketCount", Terms.class);
		method.setAccessible(true);

		long result = (long) method.invoke(eventServiceImpl, terms);

		assertEquals(7L, result);
	}

	@Test
	void testGetTrueBucketCount_mixedKeys() throws Exception {

		Terms.Bucket bucket1 = mock(Terms.Bucket.class);
		when(bucket1.getKey()).thenReturn(Boolean.TRUE);
		when(bucket1.getDocCount()).thenReturn(5L);

		Terms.Bucket bucket2 = mock(Terms.Bucket.class);
		when(bucket2.getKey()).thenReturn("true");
		when(bucket2.getDocCount()).thenReturn(8L);

		Terms.Bucket bucket3 = mock(Terms.Bucket.class);
		when(bucket3.getKey()).thenReturn("false");
		lenient().when(bucket3.getDocCount()).thenReturn(100L);

		Terms terms = mock(Terms.class);
		when(terms.getBuckets()).thenReturn((List) Arrays.asList(bucket1, bucket2, bucket3));

		Method method = EventServiceImpl.class.getDeclaredMethod("getTrueBucketCount", Terms.class);
		method.setAccessible(true);

		long result = (long) method.invoke(eventServiceImpl, terms);

		assertEquals(13L, result);
	}

	@Test
	void testExecuteSearchRequest_usingReflection() throws Exception {

		SearchRequest searchRequest = new SearchRequest();

		SearchResponse searchResponse = mock(SearchResponse.class);
		Aggregations aggregations = mock(Aggregations.class);
		ParsedDateHistogram histogram = mock(ParsedDateHistogram.class);

		Histogram.Bucket timeBucket = mock(Histogram.Bucket.class);
		ParsedTerms severityAgg = mock(ParsedTerms.class);

		Terms.Bucket criticalBucket = mock(Terms.Bucket.class);
		Terms.Bucket highBucket = mock(Terms.Bucket.class);
		Terms.Bucket mediumBucket = mock(Terms.Bucket.class);
		Terms.Bucket lowBucket = mock(Terms.Bucket.class);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		when(searchResponse.getAggregations()).thenReturn(aggregations);
		when(aggregations.get("by_interval")).thenReturn(histogram);
		when(histogram.getBuckets()).thenReturn((List) List.of(timeBucket));

		when(timeBucket.getKeyAsString()).thenReturn(ZonedDateTime.now().toString());

		when(timeBucket.getAggregations()).thenReturn(aggregations);
		when(aggregations.get("by_severity")).thenReturn(severityAgg);

		when(severityAgg.getBuckets()).thenReturn((List) List.of(criticalBucket, highBucket, mediumBucket, lowBucket));

		when(criticalBucket.getKeyAsString()).thenReturn("critical");
		when(criticalBucket.getDocCount()).thenReturn(5L);

		when(highBucket.getKeyAsString()).thenReturn("high");
		when(highBucket.getDocCount()).thenReturn(3L);

		when(mediumBucket.getKeyAsString()).thenReturn("medium");
		when(mediumBucket.getDocCount()).thenReturn(2L);

		when(lowBucket.getKeyAsString()).thenReturn("low");
		when(lowBucket.getDocCount()).thenReturn(1L);

		Method method = EventServiceImpl.class.getDeclaredMethod("executeSearchRequest", SearchRequest.class);

		method.setAccessible(true);

		List<EventGraphDTO> result = (List<EventGraphDTO>) method.invoke(eventServiceImpl, searchRequest);

		assertNotNull(result);
		assertEquals(1, result.size());

		EventGraphDTO dto = result.get(0);
		assertEquals(5L, dto.getCritical());
		assertEquals(3L, dto.getHigh());
		assertEquals(2L, dto.getMedium());
		assertEquals(1L, dto.getLow());
	}

	@Test
	void testMapEntityToDto_usingReflection_fullCoverage() throws Exception {

		CustomViewEntity entity = new CustomViewEntity();
		entity.setId("123");
		entity.setViewName("My View");
		entity.setStartTime(1800000);
		entity.setEndTime(15000);
		entity.setQuery("status:error");
		entity.setSelectedDataWarehouseIndex(List.of("sl"));

		CustomViewEntity.FilteredOptions foEntity = new CustomViewEntity.FilteredOptions();
		foEntity.setAccordianData(Map.of());
		foEntity.setFilterStartTime(18000);
		foEntity.setFilterEndTime(1900);
		entity.setFilteredOptions(foEntity);

		CustomViewEntity.Duration durEntity = new CustomViewEntity.Duration();
		durEntity.setDurationStartTime(18000);
		durEntity.setDurationEndTime(25000000);
		durEntity.setDuration("1h");
		entity.setDuration(durEntity);

		CustomViewEntity.DataWarehouse dw1 = new CustomViewEntity.DataWarehouse();
		dw1.setId("dw1");
		dw1.setName("Elastic");
		dw1.setSelected(true);

		CustomViewEntity.DataWarehouse dw2 = new CustomViewEntity.DataWarehouse();
		dw2.setId("dw2");
		dw2.setName("Splunk");
		dw2.setSelected(false);

		entity.setSelectedDataWarehouse(List.of(dw1, dw2));

		Method method = EventServiceImpl.class.getDeclaredMethod("mapEntityToDto", CustomViewEntity.class);
		method.setAccessible(true);

		CustomViewDTO dto = (CustomViewDTO) method.invoke(eventServiceImpl, entity);

		assertNotNull(dto);

		assertEquals("123", dto.getId());
		assertEquals("My View", dto.getViewName());
		assertEquals("status:error", dto.getQuery());
		assertNotNull(dto.getFilteredOptions());

		assertNotNull(dto.getDuration());
		assertEquals("1h", dto.getDuration().getDuration());

		assertNotNull(dto.getSelectedDataWarehouse());
		assertEquals(2, dto.getSelectedDataWarehouse().size());

		CustomViewDTO.DataWarehouse dtoDw1 = dto.getSelectedDataWarehouse().get(0);
		assertEquals("dw1", dtoDw1.getId());
		assertEquals("Elastic", dtoDw1.getName());
		assertTrue(dtoDw1.isSelected());

		CustomViewDTO.DataWarehouse dtoDw2 = dto.getSelectedDataWarehouse().get(1);
		assertEquals("dw2", dtoDw2.getId());
		assertEquals("Splunk", dtoDw2.getName());
		assertFalse(dtoDw2.isSelected());
	}
	
	@Test
    void testGetEventGroupDetails_success() throws Exception {

        String eventId = "E1";

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(
                Map.of(
                        "eventClassificationID", "EC1",
                        "header1", "value1",
                        "header2", "value2"
                )
        );

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        EventClassificationEntity entity = mock(EventClassificationEntity.class);
        BuilderMode builderMode = mock(BuilderMode.class);

        when(builderMode.getEventEntityHeaders()).thenReturn(List.of("header1", "header2"));
        when(entity.getBuilderMode()).thenReturn(builderMode);

        when(eventClassificationRepository.findByEventClassificationId("EC1"))
                .thenReturn(Optional.of(entity));

        ResponseDTO response = eventServiceImpl.getEventGroupDetails(eventId);

        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals("value1", data.get("header1"));
        assertEquals("value2", data.get("header2"));
    }
	
	@Test
    void testGetIServeCiDetails_success() throws Exception {

        String eventId = "E1";
        String schemaName = "schema1";

        Map<String, String> lookup = Map.of("key1", "val1");
        Map<String, Map<String, String>> sourceMap = Map.of("sourceA", lookup);
        Map<String, Map<String, Map<String, String>>> ciMapping =
                Map.of(schemaName, sourceMap);

        IserveCiDetailsMappingEntity entity = mock(IserveCiDetailsMappingEntity.class);
        when(entity.getCiMappingDetails()).thenReturn(ciMapping);
        when(iserveCiDetailsMappingRepository.findFirstBy())
                .thenReturn(Optional.of(entity));

        when(restHighLevelClient.indices()).thenReturn(indicesClient);

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
        when(aliasResponse.getAliases()).thenReturn(Map.of("index1", Set.of()));
        when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
                .thenReturn(aliasResponse);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(Map.of("ci_name", "CI1"));

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        ResponseDTO response = eventServiceImpl.getIServeCiDetails(eventId, schemaName);

        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals("sourceA", data.get("source"));
        assertEquals(lookup, data.get("lookup"));
        assertFalse(((List<?>) data.get("ciDetails")).isEmpty()); 
    }
	
	 @Test
	    void testGetLogIngestionVolumes_success() throws Exception {

	        LogDashboardRequestDTO dto = new LogDashboardRequestDTO();
	        dto.setDateLakeIndexNames(List.of("index1"));
	        dto.setStartTime(1500000);
	        dto.setEndTime(1000000);

	        when(restHighLevelClient.indices()).thenReturn(indicesClient);

	        AliasMetadata aliasMetadata = AliasMetadata.builder("alias1").build();
	        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
	        when(aliasResponse.getAliases()).thenReturn(Map.of("index1", Set.of(aliasMetadata)));
	        when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
	                .thenReturn(aliasResponse);

	        ParsedStringTerms terms = mock(ParsedStringTerms.class);
	        Terms.Bucket termsBucket = mock(Terms.Bucket.class);
	        when(termsBucket.getKeyAsString()).thenReturn("index1");
	        when(termsBucket.getDocCount()).thenReturn(5L);
	        when(terms.getBuckets()).thenReturn((List)List.of(termsBucket));

	        Histogram.Bucket histogramBucket = mock(Histogram.Bucket.class);
	        ZonedDateTime zdt = ZonedDateTime.now();
	        when(histogramBucket.getKey()).thenReturn(zdt);

	        Aggregations subAgg = mock(Aggregations.class);
	        when(subAgg.get("by_index")).thenReturn(terms);
	        when(histogramBucket.getAggregations()).thenReturn(subAgg);

	        ParsedDateHistogram histogram = mock(ParsedDateHistogram.class);
	        when(histogram.getBuckets()).thenReturn((List)List.of(histogramBucket));

	        Aggregations aggregations = mock(Aggregations.class);
	        when(aggregations.get("time_windows")).thenReturn(histogram);

	        SearchResponse searchResponse = mock(SearchResponse.class);
	        when(searchResponse.getAggregations()).thenReturn(aggregations);

	        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	                .thenReturn(searchResponse);

	        Map<String, Object> result =
	                eventServiceImpl.getLogIngestionVolumes(dto, 60);

	        assertNotNull(result);
	        assertTrue(result.containsKey("data"));
	    }
	 
	 @Test
	    void testGetActiveLogPercentage_success() throws Exception {

	        LogDashboardRequestDTO dto = new LogDashboardRequestDTO();
	        dto.setDateLakeIndexNames(List.of("index1", "index2"));
	        dto.setStartTime(1400000);
	        dto.setEndTime(172589445);

	        when(restHighLevelClient.indices()).thenReturn(indicesClient);

	        AliasMetadata alias1 = AliasMetadata.builder("alias1").build();
	        AliasMetadata alias2 = AliasMetadata.builder("alias2").build();

	        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
	        when(aliasResponse.getAliases()).thenReturn(
	                Map.of(
	                        "index1", Set.of(alias1),
	                        "index2", Set.of(alias2)
	                )
	        );

	        when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
	                .thenReturn(aliasResponse);

	        Terms.Bucket bucket1 = mock(Terms.Bucket.class);
	        Terms.Bucket bucket2 = mock(Terms.Bucket.class);

	        ParsedStringTerms parsedTerms = mock(ParsedStringTerms.class);
	        when(parsedTerms.getBuckets()).thenReturn((List)List.of(bucket1, bucket2));

	        Histogram.Bucket histogramBucket = mock(Histogram.Bucket.class);
	        when(histogramBucket.getKey()).thenReturn(ZonedDateTime.now());

	        Aggregations subAgg = mock(Aggregations.class);
	        when(subAgg.get("by_index")).thenReturn(parsedTerms);
	        when(histogramBucket.getAggregations()).thenReturn(subAgg);

	        ParsedDateHistogram histogram = mock(ParsedDateHistogram.class);
	        when(histogram.getBuckets()).thenReturn((List)List.of(histogramBucket));
 
	        Aggregations aggregations = mock(Aggregations.class);
	        when(aggregations.get("time_windows")).thenReturn(histogram);

	        SearchResponse searchResponse = mock(SearchResponse.class);
	        when(searchResponse.getAggregations()).thenReturn(aggregations);

	        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	                .thenReturn(searchResponse);

	        Map<String, Object> result =
	                eventServiceImpl.getActiveLogPercentage(dto, 60);

	        assertNotNull(result);
	        assertTrue(result.containsKey("data"));
	        List<?> data = (List<?>) result.get("data");
	        assertFalse(data.isEmpty());
	    }
	 
	 @Test
	 void testGetEventLog_success() throws Exception {

	     EventLogRequestDTO dto = new EventLogRequestDTO();
	     dto.setStartTime(System.currentTimeMillis() - 10000);
	     dto.setEndTime(System.currentTimeMillis());
	     dto.setIndices(Set.of("schema1"));
	     dto.setPage(0);
	     dto.setSize(10);
	     dto.setQuery("test");

	     Map<String, Set<String>> headers = new HashMap<>();
	     headers.put("severity", Set.of("HIGH"));
	     dto.setHeaders(headers);

	     when(parserService.queryStringParser(anyString()))
	             .thenReturn(QueryBuilders.matchAllQuery());

	     SearchHits searchHits = mock(SearchHits.class);
	     TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
	    lenient(). when(searchHits.getTotalHits()).thenReturn(totalHits);

	     SearchResponse searchResponse = mock(SearchResponse.class);
	     when(searchResponse.getHits()).thenReturn(searchHits);

	     when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	             .thenReturn(searchResponse);

	     Map<String, Object> result = eventServiceImpl.getEventLog(dto);

	     assertNotNull(result);
	 }

	 @Test
	    void testEventToAlertFunnel_coverTotalsBlock() throws Exception {

	        PieChartSpecificDTO dto = new PieChartSpecificDTO();
	        dto.setDateWarehouseIndexNames(List.of("schema1"));
	        dto.setStartTime(System.currentTimeMillis() - 10000);
	        dto.setEndTime(System.currentTimeMillis());

	        SearchHits hits1 = mock(SearchHits.class);
	        when(hits1.getTotalHits())
	                .thenReturn(new TotalHits(20L, TotalHits.Relation.EQUAL_TO));

	        SearchHits hits2 = mock(SearchHits.class);
	        when(hits2.getTotalHits())
	                .thenReturn(new TotalHits(10L, TotalHits.Relation.EQUAL_TO));

	        SearchResponse resp1 = mock(SearchResponse.class);
	        when(resp1.getHits()).thenReturn(hits1);

	        SearchResponse resp2 = mock(SearchResponse.class);
	        when(resp2.getHits()).thenReturn(hits2);

	        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	                .thenReturn(resp1)
	                .thenReturn(resp2);

	        Map<String,Object> logsMap = Map.of("count",100.0);
	        ResponseDTO logsDTO = new ResponseDTO(true,logsMap,null);

	        Map<String,Object> eventsMap = Map.of("count",50.0);
	        ResponseDTO eventsDTO = new ResponseDTO(true,eventsMap,null);

	        when(systemOverviewService.getTotalLogsDetails(anyLong(),anyLong()))
	                .thenReturn(logsDTO);

	        when(systemOverviewService.getTotalEventsDetails(anyLong(),anyLong()))
	                .thenReturn(eventsDTO);

	        ResponseDTO result = eventServiceImpl.eventToAlertFunnel(dto);

//	        assertTrue(result.isSuccess());
//	        assertFalse(((List<?>)result.getData()).isEmpty());
	    }
	 

	    @Test
	    void testCreateResponseEntry_usingReflection() throws Exception {

	        Method method = EventServiceImpl.class
	                .getDeclaredMethod("createResponseEntry", String.class, long.class, BigDecimal.class);
	        method.setAccessible(true);

	        Map<String, Object> result =
	                (Map<String, Object>) method.invoke(eventServiceImpl, "TestLabel", 10L, BigDecimal.TEN);

	        assertNotNull(result);
	        assertEquals("TestLabel", result.get("label"));
	        assertEquals(10L, result.get("value"));
	        assertEquals(BigDecimal.TEN, result.get("percent"));
	    }

	    @Test
	    void testCalculatePercentage_positive_usingReflection() throws Exception {

	        Method method = EventServiceImpl.class
	                .getDeclaredMethod("calculatePercentage", long.class, long.class);
	        method.setAccessible(true);

	        BigDecimal result =
	                (BigDecimal) method.invoke(eventServiceImpl, 100L, 20L);

	        assertEquals(new BigDecimal("80.0000"), result);
	    }

	    @Test
	    void testCalculatePercentage_zero_usingReflection() throws Exception {

	        Method method = EventServiceImpl.class
	                .getDeclaredMethod("calculatePercentage", long.class, long.class);
	        method.setAccessible(true);

	        BigDecimal result =
	                (BigDecimal) method.invoke(eventServiceImpl, 0L, 20L);

	        assertEquals(BigDecimal.ZERO, result);
	    }
 
}
