package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.global.ParsedGlobal;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ParsedCardinality;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.cats.acl.token.client.util.JwtUtils;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.entity.AlertCustomViewEntity;
import com.in2it.cats.workstation.entity.AlertDefinitionEntity;
import com.in2it.cats.workstation.entity.AlertTagEntity;
import com.in2it.cats.workstation.entity.IntegrationEntity;
import com.in2it.cats.workstation.entity.RunbookInstanceEntity;
import com.in2it.cats.workstation.entity.WidgetEntity;
import com.in2it.cats.workstation.enums.AlertStatusEnum;
import com.in2it.cats.workstation.enums.IndicesEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.feign.ITSMFeign;
import com.in2it.cats.workstation.model.AddAlertTagDTO;
import com.in2it.cats.workstation.model.AlertCustomViewDTO;
import com.in2it.cats.workstation.model.AlertDetailsResponseDTO;
import com.in2it.cats.workstation.model.AlertListDTO;
import com.in2it.cats.workstation.model.AlertRequestDTO;
import com.in2it.cats.workstation.model.AlertVolumeGraphReqDTO;
import com.in2it.cats.workstation.model.HeaderFieldResponseDTO;
import com.in2it.cats.workstation.model.ResolveCategoryDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.model.RunbookCountDTO;
import com.in2it.cats.workstation.model.RunbookInstanceDTO;
import com.in2it.cats.workstation.model.WorkLogDTO;
import com.in2it.cats.workstation.model.WorklogDetailsDTO;
import com.in2it.cats.workstation.repository.AlertCustomViewRepository;
import com.in2it.cats.workstation.repository.AlertDefinitionRepository;
import com.in2it.cats.workstation.repository.AlertStatusRepository;
import com.in2it.cats.workstation.repository.AlertTagRepository;
import com.in2it.cats.workstation.repository.IntegrationRepository;
import com.in2it.cats.workstation.repository.ResolutionCategoryMasterRepository;
import com.in2it.cats.workstation.repository.RunbookInstanceRepository;
import com.in2it.cats.workstation.repository.WidgetRepository;
import com.in2it.cats.workstation.serviceImpl.AlertServiceImpl;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
public class AlertServiceImplTest {
	@Spy
	@InjectMocks
	private AlertServiceImpl alertServiceImpl;
	@Mock
	private ResolutionCategoryMasterRepository resolutionCategoryMasterRepository;
	@Mock
	private AlertStatusRepository alertStatusRepository;
	@Mock
	private HttpServletRequest httpServletRequest;
	@Mock
	private JwtUtils jwtUtil;
	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private AlertKpiService alertKpiService;
	@Mock
	private AlertDefinitionRepository alertDefinitionRepository;
	@Mock
	private ITSMFeign itsmFeign;
	@Mock
	private AlertTagRepository alertTagRepository;
	@Mock
	private AlertCustomViewRepository alertCustomViewRepository;
	@Mock
	private ModelMapper modelMapper;
	@Mock
	private WidgetRepository widgetRepository;
	@Mock
	private RunbookInstanceRepository runbookInstanceRepository;
	@Mock
	private IntegrationRepository integrationRepository;

	@Test
	void shouldReturnJustNow() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime now = LocalDateTime.now(ZONE);

		String result = alertServiceImpl.getTimeAgo(now, ZONE);

		assertEquals("Just now", result);
	}

	@Test
	void shouldReturnMinutesAgo() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusMinutes(5);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("5 minutes ago", result);
	}

	@Test
	void shouldReturnHoursAndMinutesAgo() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusHours(2).minusMinutes(30);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("2 hours 30 minutes ago", result);
	}

	@Test
	void shouldReturnDaysAgo() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusDays(3);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("3 days ago", result);
	}

	@Test
	void shouldReturnMonthsAndDaysAgo() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusMonths(1).minusDays(5);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("1 month 5 days ago", result);
	}

	@Test
	void shouldReturnYearsAgo() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusYears(2);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("2 years ago", result);
	}

	@Test
	void shouldHandleCrossMidnightNegativeDuration() {
		ZoneId ZONE = ZoneId.of("UTC");
		LocalDateTime time = LocalDateTime.now(ZONE).minusDays(1).plusHours(1);

		String result = alertServiceImpl.getTimeAgo(time, ZONE);

		assertEquals("23 hours ago", result);
	}

	@Test
	void testGetAllResolutionCategory() {
		when(resolutionCategoryMasterRepository.findAll()).thenReturn(List.of());
		ResponseDTO responseDTO = alertServiceImpl.getAllResolutionCategory();
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testGetAlertStatus() {
		when(alertStatusRepository.findAll()).thenReturn(List.of());
		ResponseDTO responseDTO = alertServiceImpl.getAlertStatus();
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testUpdateAlertStatus_success() throws Exception {

		String alertId = "alert123";
		String status = AlertStatusEnum.ACKNOWLEDGED.getValue();

		when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer token");
		when(jwtUtil.getDecryptedToken("Bearer token")).thenReturn("decryptedToken");
		when(jwtUtil.getUserNameFromJwtToken("decryptedToken")).thenReturn("testUser");

		SearchHit searchHit = mock(SearchHit.class);
		when(searchHit.getIndex()).thenReturn("alerts");
		when(searchHit.getId()).thenReturn("1");

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put(Constants.ALERT_STATUS, AlertStatusEnum.NEW.getValue());
		when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { searchHit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(null);

		ResponseDTO response = alertServiceImpl.updateAlertStatus(alertId, status);

		assertNotNull(response);
		assertTrue(response.isSuccess());
	}

	@Test
	void testResolveCategoryStatus_Success() throws Exception {

		ResolveCategoryDTO dto = new ResolveCategoryDTO();
		dto.setAlertId("alertId");
		dto.setResolutionCategory("AutoResolved");
		dto.setReason("Issue fixed");

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put(Constants.ALERT_STATUS, "Open");

		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsMap()).thenReturn(sourceMap);
		when(hit.getIndex()).thenReturn("alert-index");
		when(hit.getId()).thenReturn("1");

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		UpdateResponse updateResponse = mock(UpdateResponse.class);
		when(updateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);

		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(updateResponse);

		doReturn(new ResponseDTO(true, null, null)).when(alertServiceImpl).updateAlertStatus(dto.getAlertId(),
				"Resolved");

		ResponseDTO response = alertServiceImpl.resolveCategoryStatus(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		verify(restHighLevelClient).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
		verify(restHighLevelClient).update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT));
		verify(alertServiceImpl).updateAlertStatus(dto.getAlertId(), "Resolved");
	}

	@Test
	void testGetAlertData_Success() throws Exception {

		AlertRequestDTO requestDTO = new AlertRequestDTO();
		requestDTO.setStartTime(System.currentTimeMillis() - 60000);
		requestDTO.setEndTime(System.currentTimeMillis());
		requestDTO.setFilterInfo(Map.of("severity", Set.of("HIGH")));

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);
		TotalHits totalHits = new TotalHits(2, TotalHits.Relation.EQUAL_TO);

		when(searchResponse.getHits()).thenReturn(searchHits);
		when(searchHits.getTotalHits()).thenReturn(totalHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, List<Map<String, Object>>> extractedData = new HashMap<>();
		extractedData.put("rows", List.of(Map.of("alertId", "A1"), Map.of("alertId", "A2")));

		doReturn(extractedData).when(alertServiceImpl).extractDataFromSearchResponse(any(SearchResponse.class));

		when(alertKpiService.getOperationalEfficiencyKpis(anyLong(), anyLong()))
				.thenReturn(Map.of("kpi", "operational"));

		when(alertKpiService.getAlertQualityAndAccuracyKpis(anyLong(), anyLong()))
				.thenReturn(Map.of("kpi", "accuracy"));

		doReturn(Map.of("volume", 100)).when(alertServiceImpl).getAlertVolumeGraph(any(AlertVolumeGraphReqDTO.class));

		Map<String, Object> response = alertServiceImpl.getAlertData("room1", requestDTO);

		assertNotNull(response);
		assertEquals(2L, response.get("total_count"));

//		List<?> rows = (List<?>) response.get("rows");
//		assertEquals(2, rows.size());

		assertTrue(response.containsKey("kpiGraph"));
		assertTrue(response.containsKey("volumeGraph"));

		verify(restHighLevelClient).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));

		verify(alertKpiService).getOperationalEfficiencyKpis(anyLong(), anyLong());

		verify(alertKpiService).getAlertQualityAndAccuracyKpis(anyLong(), anyLong());
	}

	@Test
	void testExtractDataFromSearchResponse_Success() {

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);
		SearchHit searchHit = mock(SearchHit.class);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("schemaName", "alert_index");
		sourceMap.put("timestamp", "2024-01-01T10:15:30Z");
		sourceMap.put("id", "1");
		sourceMap.put("alertId", "ALERT_1");
		sourceMap.put("severity", "HIGH");
		sourceMap.put("alertStatus", "New");
		sourceMap.put("alertName", "CPU Alert");
		sourceMap.put(Constants.EVENT_ID, "EVT_1");
		sourceMap.put("alertTags", List.of("tag1"));
		sourceMap.put("pipelineId", "PIPE_1");
		sourceMap.put("ticketId", "TICKET_1");

		when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { searchHit });
		when(searchResponse.getHits()).thenReturn(searchHits);

		Map<String, List<Map<String, Object>>> result = alertServiceImpl.extractDataFromSearchResponse(searchResponse);

		assertNotNull(result);
		assertTrue(result.containsKey("rows"));

		List<Map<String, Object>> rows = result.get("rows");
		assertEquals(1, rows.size());

		Map<String, Object> row = rows.get(0);
		assertEquals("ALERT_1", row.get("alertId"));
		assertEquals("HIGH", row.get("severity"));
		assertEquals("New", row.get("alertStatus"));
		assertEquals("CPU Alert", row.get("alertTitle"));
		assertEquals("TICKET_1", row.get("ticketId"));
		assertEquals("PIPE_1", row.get("dataPipelineId"));
		assertEquals("alert_index", row.get("schemaName"));
	}

	@Test
	void testGetAlertDetails_Success() throws Exception {

		String alertId = "ALERT_1";

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);
		SearchHit searchHit = mock(SearchHit.class);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("oid", null);
		sourceMap.put("timestamp", "2024-01-01T10:15:30Z");
		sourceMap.put("alertName", "CPU Alert");
		sourceMap.put("owner", "admin");
		sourceMap.put("resolutionCategory", "AutoResolved");
		sourceMap.put("reason", "Issue fixed");
		sourceMap.put("ticketId", "TICKET_1");
		sourceMap.put("alertTags", List.of("infra", "cpu"));
		AlertDefinitionEntity.RuleLogic ruleLogic = new AlertDefinitionEntity.RuleLogic();
		when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { searchHit });
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		AlertDefinitionEntity alertDefinition = mock(AlertDefinitionEntity.class);
		AlertDefinitionEntity.AlertAction alertAction = mock(AlertDefinitionEntity.AlertAction.class);

		when(alertAction.getWaitTime()).thenReturn(5L);
		when(alertAction.getTimeUnit()).thenReturn("MINUTES");
		when(alertDefinition.getAlertActions()).thenReturn(List.of(alertAction));

		when(alertDefinition.getAlertClearLogic()).thenReturn(new AlertDefinitionEntity.AlertClearLogic());

		when(alertDefinition.getRuleLogic()).thenReturn(ruleLogic);
		when(alertDefinition.getSchemaName()).thenReturn("schema1");

		when(alertDefinitionRepository.findByAlertName("CPU Alert")).thenReturn(Optional.of(alertDefinition));

		ResponseDTO response = alertServiceImpl.getAlertDetails(alertId);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		AlertDetailsResponseDTO data = (AlertDetailsResponseDTO) response.getData();

		assertNotNull(data);
		assertEquals("TICKET_1", data.getTicketId());
		assertEquals("admin", data.getAlertInformation().getOwner());
		assertEquals("AutoResolved", data.getAlertInformation().getResolutionCategory());
		assertEquals("Issue fixed", data.getAlertInformation().getReason());
		assertEquals("5 MINUTES", data.getTriggerConditions().getAlertWaitTime());
		assertEquals(List.of("infra", "cpu"), data.getAlertInformation().getTags());

		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testCreateWorkLog_WithTicketId_Success() throws Exception {

		WorkLogDTO dto = new WorkLogDTO();
		dto.setTicketId("INC-1234");
		dto.setWorklogEntry("Issue resolved");

		// Mock userInfo() method dependencies
		when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer token");
		when(jwtUtil.getDecryptedToken("Bearer token")).thenReturn("decryptedToken");
		when(jwtUtil.getUserNameFromJwtToken("decryptedToken")).thenReturn("testUser");

		// Mock getTicketIdKey() method dependencies
		SearchHit searchHit = mock(SearchHit.class);
		when(searchHit.getSourceAsMap()).thenReturn(Map.of("ticketIdKey", 12345L));

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { searchHit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		// Mock itsmFeign.createWorkLogEntry() 
		when(itsmFeign.createWorkLogEntry(eq(1.0f), anyString(), isNull()))
				.thenReturn(Map.of("success", true));

		ResponseDTO response = alertServiceImpl.createWorkLog(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertEquals("WorklogEntry created successfully", response.getData());

	}

	@Test
	void testGetWorkflowLogEntry_WithTicketId_Success() {

		String ticketId = "INC-123";
		String id = "alert-1";

		IntegrationEntity integration = new IntegrationEntity();
		integration.setPublicLog(List.of(new IntegrationEntity.WorkLogData()));
		integration.setPrivateLog(List.of(new IntegrationEntity.WorkLogData()));

		when(integrationRepository.findByRef(ticketId)).thenReturn(Optional.of(integration));

		ResponseDTO response = alertServiceImpl.getWorkflowLogEntry(id, ticketId);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertTrue(data.containsKey("public"));
		assertTrue(data.containsKey("private"));
	}

	@Test
	void testGetAlertVolumeGraph_Success() throws Exception {

		AlertVolumeGraphReqDTO reqDTO = new AlertVolumeGraphReqDTO();
		reqDTO.setStartTime(System.currentTimeMillis() - 60000);
		reqDTO.setEndTime(System.currentTimeMillis());

		SearchResponse searchResponse = mock(SearchResponse.class);
		Aggregations aggregations = mock(Aggregations.class);
		ParsedDateHistogram dateHistogram = mock(ParsedDateHistogram.class);
		Histogram.Bucket bucket = mock(Histogram.Bucket.class);
		ParsedStringTerms severityTerms = mock(ParsedStringTerms.class);
		Terms.Bucket criticalBucket = mock(Terms.Bucket.class);

		when(criticalBucket.getKeyAsString()).thenReturn("Critical");
		when(criticalBucket.getDocCount()).thenReturn(5L);

		when(severityTerms.getBuckets()).thenReturn((List) List.of(criticalBucket));
		when(bucket.getKeyAsString()).thenReturn("2024-01-01T10:15:00.000Z");
		when(bucket.getAggregations()).thenReturn(aggregations);

		when(aggregations.get("by_severity")).thenReturn(severityTerms);
		when(dateHistogram.getBuckets()).thenReturn((List) List.of(bucket));
		when(searchResponse.getAggregations()).thenReturn(aggregations);
		when(aggregations.get("severities_time")).thenReturn(dateHistogram);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, Object> response = alertServiceImpl.getAlertVolumeGraph(reqDTO);

		assertNotNull(response);
		assertEquals("Alert Volume Over Time", response.get("title"));
		assertEquals(true, response.get("checked"));

		List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

		assertEquals(1, data.size());
		Map<String, Object> point = data.get(0);

		assertEquals("10:15", point.get("time"));
		assertEquals(5L, point.get("Critical"));
		assertEquals(0L, point.get("High"));
		assertEquals(0L, point.get("Medium"));
		assertEquals(0L, point.get("Low"));

		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetAlertHeaderWithCount_Success() throws Exception {

		IndicesClient indicesClient = mock(IndicesClient.class);
		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);

		Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
		aliasMap.put("alert-index-1", Set.of());

		when(aliasResponse.getAliases()).thenReturn(aliasMap);
		when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(aliasResponse);

		GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
		MappingMetadata mappingMetadata = mock(MappingMetadata.class);

		Map<String, Object> properties = Map.of("severity", Map.of("type", "keyword"), "alertStatus",
				Map.of("type", "keyword"));

		Map<String, Object> sourceMap = Map.of("properties", properties);

		when(mappingMetadata.getSourceAsMap()).thenReturn(sourceMap);
		when(mappingsResponse.mappings()).thenReturn(Map.of("alert-index-1", mappingMetadata));

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mappingsResponse);

		SearchResponse searchResponse = mock(SearchResponse.class);
		Aggregations aggregations = mock(Aggregations.class);
		ParsedGlobal globalAgg = mock(ParsedGlobal.class);

		ParsedCardinality severityCardinality = mock(ParsedCardinality.class);
		ParsedCardinality statusCardinality = mock(ParsedCardinality.class);

		when(severityCardinality.getValue()).thenReturn(5L);
		when(statusCardinality.getValue()).thenReturn(3L);

		when(globalAgg.getAggregations()).thenReturn(aggregations);
		when(aggregations.get("severity_cardinality")).thenReturn(severityCardinality);
		when(aggregations.get("alertStatus_cardinality")).thenReturn(statusCardinality);

		when(searchResponse.getAggregations()).thenReturn(aggregations);
		when(aggregations.get("all_docs")).thenReturn(globalAgg);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = alertServiceImpl.getAlertHeaderWithCount();

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, List<HeaderFieldResponseDTO>> data = (Map<String, List<HeaderFieldResponseDTO>>) response.getData();

		assertTrue(data.containsKey("Alert Metadata"));

		List<HeaderFieldResponseDTO> headers = data.get("Alert Metadata");
		assertEquals(2, headers.size());

		verify(restHighLevelClient, times(1)).search(any(), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetAlert_Success() throws Exception {

		String alertId = "ALERT-123";
		SearchResponse searchResponse = mock(SearchResponse.class);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		SearchResponse result = alertServiceImpl.getAlert(alertId);

		assertNotNull(result);
		assertEquals(searchResponse, result);

		ArgumentCaptor<SearchRequest> captor = ArgumentCaptor.forClass(SearchRequest.class);

		verify(restHighLevelClient).search(captor.capture(), eq(RequestOptions.DEFAULT));

		SearchRequest capturedRequest = captor.getValue();

		assertArrayEquals(new String[] { IndicesEnum.ALERTS.getValue() }, capturedRequest.indices());

		String queryString = capturedRequest.source().query().toString();
		assertTrue(queryString.contains("alertId"));
		assertTrue(queryString.contains(alertId));
	}

	@Test
	void testApplyTagsOnAlert_UpdateSuccess() throws Exception {

		AddAlertTagDTO dto = new AddAlertTagDTO();
		dto.setAlertId("ALERT-1");
		dto.setAlertTags(List.of("tag2"));

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("alertTags", List.of("tag1"));

		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsMap()).thenReturn(sourceMap);
		when(hit.getIndex()).thenReturn("alerts-index");
		when(hit.getId()).thenReturn("doc-1");

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });
		when(alertTagRepository.findByNameIn(dto.getAlertTags())).thenReturn(List.of(new AlertTagEntity()));
		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		doReturn(searchResponse).when(alertServiceImpl).getAlert("ALERT-1");

		UpdateResponse updateResponse = mock(UpdateResponse.class);
		when(updateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);

		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(updateResponse);

		ResponseDTO response = alertServiceImpl.applyTagsOnAlert(dto);

		assertTrue(response.isSuccess());

		verify(restHighLevelClient).update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetAlertTags() {
		when(alertTagRepository.findAll()).thenReturn(List.of(new AlertTagEntity()));
		ResponseDTO responseDTO = alertServiceImpl.getAlertTags();
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testSaveAndUpdateAlertView() {

		AlertCustomViewDTO alertCustomViewDTO = new AlertCustomViewDTO();
		alertCustomViewDTO.setId("id");

		AlertCustomViewEntity entity = new AlertCustomViewEntity();
		entity.setId("id");

		ReflectionTestUtils.setField(alertServiceImpl, "modelMapper", modelMapper);

		when(alertCustomViewRepository.findById("id")).thenReturn(Optional.of(entity));

		doNothing().when(modelMapper).map(any(AlertCustomViewDTO.class), any(AlertCustomViewEntity.class));

		when(alertCustomViewRepository.save(any(AlertCustomViewEntity.class))).thenReturn(entity);

		ResponseDTO responseDTO = alertServiceImpl.saveAndUpdateAlertView(alertCustomViewDTO);

		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testSaveAndUpdateAlertView_ElseCase() {

		AlertCustomViewDTO alertCustomViewDTO = new AlertCustomViewDTO();
		alertCustomViewDTO.setName("name");
		when(alertCustomViewRepository.existsByName(alertCustomViewDTO.getName())).thenReturn(false);
		ResponseDTO responseDTO = alertServiceImpl.saveAndUpdateAlertView(alertCustomViewDTO);
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testGetViewDropDown() {

		AlertCustomViewEntity entity = new AlertCustomViewEntity();
		entity.setId("id");
		entity.setName("name");

		List<AlertCustomViewEntity> entityList = new ArrayList<>();
		entityList.add(entity);

		when(alertCustomViewRepository.findAll()).thenReturn(entityList);

		ResponseDTO response = alertServiceImpl.getViewDropDown();

		assertTrue(response.isSuccess());
	}

	@Test
	void testGetViewDropDownViewDetails_Success() {

		AlertCustomViewEntity entity = new AlertCustomViewEntity();
		entity.setId("123");

		AlertCustomViewDTO dto = new AlertCustomViewDTO();

		when(alertCustomViewRepository.findById("123")).thenReturn(Optional.of(entity));

		when(modelMapper.map(entity, AlertCustomViewDTO.class)).thenReturn(dto);

		ResponseDTO response = alertServiceImpl.getViewDropDownViewDetails("123");

		assertTrue(response.isSuccess());
	}

	@Test
	void testIsUniqueData_Exists() {

		when(alertCustomViewRepository.existsByName("test")).thenReturn(true);

		ResponseDTO response = alertServiceImpl.isUniqueData("test");

		assertTrue(response.isSuccess());
		assertEquals(true, response.getData());
	}

	@Test
	void testGetWidgetData_Success() {

		WidgetEntity widget = new WidgetEntity();
		widget.setKpi("CPU_USAGE");

		when(widgetRepository.findByModuleNameAndKpiName("module", "kpi")).thenReturn(Optional.of(widget));

		ResponseDTO response = alertServiceImpl.getWidgetData("module", "kpi");

		assertTrue(response.isSuccess());
		assertEquals("CPU_USAGE", response.getData());
	}

	@Test
	void testGetInstanceDetails_Success() {

		RunbookInstanceEntity e1 = new RunbookInstanceEntity();
		e1.setInstance("inst1");
		e1.setEndTime("time1");

		RunbookInstanceEntity e2 = new RunbookInstanceEntity();
		e2.setInstance("inst1");
		e2.setEndTime("time2");

		RunbookInstanceEntity e3 = new RunbookInstanceEntity();
		e3.setInstance("inst2");
		e3.setEndTime("time3");

		List<RunbookInstanceEntity> list = List.of(e1, e2, e3);

		when(runbookInstanceRepository.findByRunbookId("rb1")).thenReturn(list);

		when(modelMapper.map(any(RunbookInstanceEntity.class), eq(RunbookInstanceDTO.class)))
				.thenReturn(new RunbookInstanceDTO());

		ResponseDTO response = alertServiceImpl.getInstanceDetails("rb1");

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertEquals(2, data.get(Constants.COUNT));
	}

	@Test
	void testGetRunbookDetails_Success() throws Exception {

		String alertId = "A1";
		String alertName = "CPU Alert";

		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsMap()).thenReturn(Map.of(Constants.ALERT_NAME, alertName));

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		AlertDefinitionEntity.AlertAction action = new AlertDefinitionEntity.AlertAction();
		action.setRunbook(true);
		action.setRunbookId("RB1");
		action.setRunbookName("Restart Service");

		AlertDefinitionEntity definition = new AlertDefinitionEntity();
		definition.setAlertActions(List.of(action));

		when(alertDefinitionRepository.findByAlertName(alertName)).thenReturn(Optional.of(definition));

		RunbookCountDTO countDTO = new RunbookCountDTO();
		countDTO.setRunbookId("A1---RB1");
		countDTO.setCount(3L);

		when(runbookInstanceRepository.countByRunbookIds(anyList())).thenReturn(List.of(countDTO));

		RunbookInstanceEntity instance = new RunbookInstanceEntity();
		instance.setEndTime("2024-01-01T10:00");

		when(runbookInstanceRepository.findTopByRunbookIdOrderByEndTimeDesc("A1---RB1"))
				.thenReturn(Optional.of(instance));

		ResponseDTO response = alertServiceImpl.getRunbookDetails(0, 10, alertId);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertEquals(1, data.get(Constants.COUNT));
	}

	@Test
	void testGetRunbookDetails_ElasticError() throws Exception {

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenThrow(new RuntimeException("ES Down"));

		assertThrows(CatsCustomException.class, () -> alertServiceImpl.getRunbookDetails(0, 10, "A1"));
	}

	@Test
	void testSaveInstanceDetails() {

		Map<String, Object> instance = new HashMap<>();
		instance.put("runbook_id", "RB1");
		when(runbookInstanceRepository.save(any(RunbookInstanceEntity.class))).thenReturn(new RunbookInstanceEntity());

		ResponseDTO response = alertServiceImpl.saveInstanceDetails(instance);

		assertTrue(response.isSuccess());
	}

	@Test
	void testUpdateAlertInfo_Success() throws Exception {

		String alertId = "A100";

		Map<String, Object> newWorkLog = new HashMap<>();
		newWorkLog.put("message", "New entry");

		SearchHit hit = mock(SearchHit.class);
		when(hit.getId()).thenReturn("doc123");
		when(hit.getIndex()).thenReturn("alerts-index");

		Map<String, Object> sourceMap = new HashMap<>();
		List<Map<String, Object>> existingWorklog = new ArrayList<>();
		existingWorklog.add(Map.of("message", "Old entry"));

		sourceMap.put("worklog", existingWorklog);

		when(hit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mock(UpdateResponse.class));

		ReflectionTestUtils.invokeMethod(alertServiceImpl, "updateAlertInfo", alertId, newWorkLog);

		verify(restHighLevelClient, times(1)).update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testUpdateAlertInfo_NoExistingWorklog() throws Exception {

		SearchHit hit = mock(SearchHit.class);
		when(hit.getId()).thenReturn("doc123");
		when(hit.getIndex()).thenReturn("alerts-index");
		when(hit.getSourceAsMap()).thenReturn(new HashMap<>());

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

		when(restHighLevelClient.update(any(), eq(RequestOptions.DEFAULT))).thenReturn(mock(UpdateResponse.class));

		ReflectionTestUtils.invokeMethod(alertServiceImpl, "updateAlertInfo", "A1", Map.of("message", "First log"));

		verify(restHighLevelClient).update(any(), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testUpdateAlertInfo_ThrowsIOException() throws Exception {

		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenThrow(new IOException("ES Down"));

		assertThrows(RuntimeException.class, () -> ReflectionTestUtils.invokeMethod(alertServiceImpl, "updateAlertInfo",
				"A1", Map.of("message", "fail")));
	}

	@Test
	void testGetWorkflowLogEntry_TicketIdProvided() {

		String ticketId = "INC-101";
		String id = "A1";

		IntegrationEntity integration = new IntegrationEntity();

		integration.setPublicLog(List.of(new IntegrationEntity.WorkLogData()));

		integration.setPrivateLog(List.of(new IntegrationEntity.WorkLogData()));

		when(integrationRepository.findByRef(ticketId)).thenReturn(Optional.of(integration));

		ResponseDTO response = alertServiceImpl.getWorkflowLogEntry(id, ticketId);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertTrue(data.containsKey("public"));
		assertTrue(data.containsKey("private"));
	}

	@Test
	void testGetWorkflowLogEntry_TicketIdNull() throws Exception {

		String id = "A1";

		Map<String, Object> log1 = new HashMap<>();
		log1.put("access", "public");
		log1.put("message", "Public log");

		Map<String, Object> log2 = new HashMap<>();
		log2.put("access", "private");
		log2.put("message", "Private log");

		List<Map<String, Object>> worklogList = List.of(log1, log2);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("worklog", worklogList);

		SearchHit hit = mock(SearchHit.class);
		when(hit.getId()).thenReturn("doc123");
		when(hit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = alertServiceImpl.getWorkflowLogEntry(id, null);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(1, ((List<?>) data.get("public")).size());
		assertEquals(1, ((List<?>) data.get("private")).size());
	}

	@Test
	void testFlattenJson_ExtractsPublicAndPrivateLogs() throws Exception {

		Map<String, Object> publicEntry = Map.of("entries", List.of(Map.of("user_login", "john", "message", "fixed")));

		Map<String, Object> privateEntry = Map.of("entries",
				List.of(Map.of("user_login", "admin", "message", "internal")));

		Map<String, Object> input = new HashMap<>();
		input.put("public_log", publicEntry);
		input.put("private_log", privateEntry);
		input.put("random_field", "ignore");

		AlertServiceImpl service = new AlertServiceImpl();

		Method method = AlertServiceImpl.class.getDeclaredMethod("flattenJson", Map.class);
		method.setAccessible(true);

		Map<String, Object> result = (Map<String, Object>) method.invoke(service, input);

		assertNotNull(result);
		assertTrue(result.containsKey("public_log"));
		assertTrue(result.containsKey("private_log"));
	}

	@Test
	void testGetAlertWorklogDetails_Success() {

		String ticketId = "REF-101";

		IntegrationEntity integration = new IntegrationEntity();
		integration.setRef(ticketId);

		WorklogDetailsDTO dto = new WorklogDetailsDTO();

		when(integrationRepository.findByRef(ticketId)).thenReturn(Optional.of(integration));

		when(modelMapper.map(integration, WorklogDetailsDTO.class)).thenReturn(dto);

		ResponseDTO response = alertServiceImpl.getAlertWorklogDetails(ticketId);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertNotNull(response.getData());

		verify(integrationRepository).findByRef(ticketId);
		verify(modelMapper).map(integration, WorklogDetailsDTO.class);
	}

	@Test
	void testGetAlertWorklogDetails_DataNotFound_ThrowsException() {

		String ticketId = "REF-404";

		when(integrationRepository.findByRef(ticketId)).thenReturn(Optional.empty());

		CatsCustomException ex = assertThrows(CatsCustomException.class,
				() -> alertServiceImpl.getAlertWorklogDetails(ticketId));

		verify(integrationRepository).findByRef(ticketId);
	}

	@Test
	void testGetAlertDetails_ElasticException() throws Exception {

		when(restHighLevelClient.search(any(), any())).thenThrow(new RuntimeException("ES failure"));

		assertThrows(Exception.class, () -> {
			alertServiceImpl.getAlertDetails("alert-123");
		});
	}

	@Test
	void testGetInstanceDetails_Empty() {

		when(runbookInstanceRepository.findByRunbookId(anyString())).thenReturn(List.of());

		ResponseDTO response = alertServiceImpl.getInstanceDetails("alert-x");

		assertTrue(response.isSuccess());
	}

	@Test
	void testExtractDataFromSearchResponse_NoHits() throws Exception {

		SearchResponse response = mock(SearchResponse.class);

		when(response.getHits()).thenReturn(SearchHits.empty());

		Method method = AlertServiceImpl.class.getDeclaredMethod("extractDataFromSearchResponse", SearchResponse.class);

		method.setAccessible(true);

		Object result = method.invoke(alertServiceImpl, response);

		assertNotNull(result);
	}

	@Test
	void testGetAlertWorklogDetails_NotFound() {

		when(integrationRepository.findByRef(anyString())).thenReturn(Optional.empty());

		assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.getAlertWorklogDetails("INC-404");
		});
	}

	@Test
	void testFlattenJson_ArrayCase() throws Exception {

		Map<String, Object> input = Map.of("logs", List.of(Map.of("msg", "ok"), Map.of("msg", "fail")));

		Method method = AlertServiceImpl.class.getDeclaredMethod("flattenJson", Map.class);

		method.setAccessible(true);

		Map<String, Object> result = (Map<String, Object>) method.invoke(alertServiceImpl, input);

		assertNotNull(result);
	}
	
	@Test
    void testGetAlertCount_success() throws Exception {

     
        Terms.Bucket bucket1 = mock(Terms.Bucket.class);
        when(bucket1.getKeyAsString()).thenReturn("HIGH");
        when(bucket1.getDocCount()).thenReturn(5L);

        Terms.Bucket bucket2 = mock(Terms.Bucket.class);
        when(bucket2.getKeyAsString()).thenReturn("LOW");
        when(bucket2.getDocCount()).thenReturn(3L);

        List<Terms.Bucket> bucketList = List.of(bucket1, bucket2);

      
        Terms terms = mock(Terms.class);
        when(terms.getBuckets()).thenReturn((List)bucketList);

      
        Aggregations aggregations = mock(Aggregations.class);
        when(aggregations.get("severity_count")).thenReturn(terms);

       
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

       
        ResponseDTO response = alertServiceImpl.getAlertCount();

        Map<String, Long> data = (Map<String, Long>) response.getData();

        assertEquals(5L, data.get("HIGH"));
        assertEquals(3L, data.get("LOW"));
        assertEquals(8L, data.get(Constants.TOTAL_COUNT));
    }

    @Test
    void testGetAlertCount_exception() throws Exception {

        when(restHighLevelClient.search(any(), any()))
                .thenThrow(new RuntimeException("Elastic down"));

        ResponseDTO response = alertServiceImpl.getAlertCount();

        assertTrue(response.isSuccess());
    }
    
    @Test
    void testGetAlertList_success() throws Exception {

    
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.ALERT_NAME, "Test Alert");
        sourceMap.put(Constants.ALERT_ID, "A1");
        sourceMap.put(Constants.ALERT_STATUS, "ACTIVE");
        sourceMap.put(Constants.SCHEMA_NAME, "Schema1");
        sourceMap.put(Constants.SEVERITY, "HIGH");

      
        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHit[] hitsArray = new SearchHit[]{hit};

       
        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(hitsArray);

      
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = alertServiceImpl.getAlertList();

        assertTrue(response.isSuccess());

        List<AlertListDTO> data = (List<AlertListDTO>) response.getData();

        assertEquals(1, data.size());
        assertEquals("Test Alert", data.get(0).getAlertName());
    }

    @Test
    void testGetAlertList_emptyHits() throws Exception {

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(searchResponse);

        ResponseDTO response = alertServiceImpl.getAlertList();

        List<?> data = (List<?>) response.getData();

        assertTrue(response.isSuccess());
        assertEquals(0, data.size());
    }

    @Test
    void testGetAlertList_exception() throws Exception {

        when(restHighLevelClient.search(any(), any()))
                .thenThrow(new IOException("Elastic failed"));

        ResponseDTO response = alertServiceImpl.getAlertList();

        assertFalse(response.isSuccess());
       
    }
    
    @Test
    void testGetAlertList_success_withoutSearchAfter() throws Exception {

        Map<String, Object> source = new HashMap<>();
        source.put(Constants.ALERT_NAME, "Alert1");
        source.put(Constants.ALERT_ID, "ID1");
        source.put(Constants.ALERT_STATUS, "ACTIVE");
        source.put(Constants.SCHEMA_NAME, "Schema1");
        source.put(Constants.SEVERITY, "HIGH");

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(source);
       lenient(). when(hit.getSortValues()).thenReturn(new Object[]{"123"});

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(searchResponse);

        ResponseDTO response = alertServiceImpl.getAlertList(null);

        assertTrue(response.isSuccess());

        Map<String,Object> data = (Map<String,Object>) response.getData();
        List<?> list = (List<?>) data.get(Constants.ALERT_SCHEMA_NAME);

        assertEquals(1, list.size());
    }
    
    @Test
    void testGetAlertList_nextSearchAfter_generated() throws Exception {

        SearchHit[] hitArray = new SearchHit[10];

        for(int i=0;i<10;i++){
            Map<String,Object> src = new HashMap<>();
            src.put(Constants.ALERT_NAME,"A");

            SearchHit hit = mock(SearchHit.class);
            when(hit.getSourceAsMap()).thenReturn(src);
          lenient().  when(hit.getSortValues()).thenReturn(new Object[]{"999"});

            hitArray[i]=hit;
        }

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(hitArray);

        SearchResponse response = mock(SearchResponse.class);
        when(response.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(response);

        ResponseDTO dto = alertServiceImpl.getAlertList("oldKey");

        Map<String,Object> data=(Map<String,Object>) dto.getData();

        assertEquals("999",data.get(Constants.SEARCH_AFTER_KEY));
    }

    @Test
    void testGetAlertList_withSearchAfterKey() throws Exception {

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{});

        SearchResponse response = mock(SearchResponse.class);
        when(response.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(), any()))
                .thenReturn(response);

        ResponseDTO dto = alertServiceImpl.getAlertList("12345");

        assertTrue(dto.isSuccess());
    }

    @Test
    void testGetPaginatedAlert_success_withFilters_andRows() throws Exception {

        AlertRequestDTO dto = new AlertRequestDTO();
        dto.setStartTime(System.currentTimeMillis()-10000);
        dto.setEndTime(System.currentTimeMillis());
        dto.setPage(0);
        dto.setSize(10);

        Map<String,Set<String>> filters=new HashMap<>();
        filters.put("severity",Set.of("HIGH"));
        dto.setFilterInfo(filters);

        SearchHits searchHits=mock(SearchHits.class);
        TotalHits totalHits=new TotalHits(5,TotalHits.Relation.EQUAL_TO);

        when(searchHits.getTotalHits()).thenReturn(totalHits);

        SearchResponse searchResponse=mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(),any()))
                .thenReturn(searchResponse);

       

        Map<String,List<Map<String,Object>>> extracted=new HashMap<>();
        extracted.put("rows",List.of(Map.of("k","v")));

        doReturn(extracted)
                .when(alertServiceImpl)
                .extractDataFromSearchResponse(any());

        Map<String,Object> result=alertServiceImpl.getPaginatedAlert(dto);

        assertEquals(5L,result.get(Constants.TOTAL_COUNT));
        assertTrue(result.containsKey("rows"));
    }

    @Test
    void testGetPaginatedAlert_emptyExtractedResponse() throws Exception {

        AlertRequestDTO dto=new AlertRequestDTO();
        dto.setStartTime(1);
        dto.setEndTime(2);
        dto.setPage(0);
        dto.setSize(5);

        SearchHits hits=mock(SearchHits.class);
        when(hits.getTotalHits())
                .thenReturn(new TotalHits(0,TotalHits.Relation.EQUAL_TO));

        SearchResponse response=mock(SearchResponse.class);
        when(response.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(),any()))
                .thenReturn(response);

    

        doReturn(new HashMap<>())
                .when(alertServiceImpl)
                .extractDataFromSearchResponse(any());

        Map<String,Object> result=alertServiceImpl.getPaginatedAlert(dto);

        assertEquals(0L,result.get(Constants.TOTAL_COUNT));
    }

    @Test
    void testGetPaginatedAlert_withoutFilters() throws Exception {

        AlertRequestDTO dto=new AlertRequestDTO();
        dto.setStartTime(1);
        dto.setEndTime(2);
        dto.setPage(0);
        dto.setSize(5);

        SearchHits hits=mock(SearchHits.class);
        when(hits.getTotalHits())
                .thenReturn(new TotalHits(1,TotalHits.Relation.EQUAL_TO));

        SearchResponse response=mock(SearchResponse.class);
        when(response.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(),any()))
                .thenReturn(response);

       

        doReturn(new HashMap<>())
                .when(alertServiceImpl)
                .extractDataFromSearchResponse(any());

        Map<String,Object> result=alertServiceImpl.getPaginatedAlert(dto);

        assertNotNull(result);
    }

    
    @Test
    void testGetPaginatedAlert_elasticException() throws Exception {

        AlertRequestDTO dto=new AlertRequestDTO();
        dto.setStartTime(1);
        dto.setEndTime(2);
        dto.setPage(0);
        dto.setSize(5);

        when(restHighLevelClient.search(any(),any()))
                .thenThrow(new RuntimeException("elastic down"));

     
       lenient(). doReturn(new HashMap<>())
                .when(alertServiceImpl)
                .extractDataFromSearchResponse(any());

        assertThrows(Exception.class,()->alertServiceImpl.getPaginatedAlert(dto));
    }

 
}
