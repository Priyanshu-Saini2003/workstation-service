package com.in2it.cats.workstation.elastic.module.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.elastic.module.enums.LogicalEnum;
import com.in2it.cats.workstation.elastic.module.model.AfterKeySearchResponseDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@ExtendWith(MockitoExtension.class)
class ElasticSearchServiceImplTest {

	@Mock
	private ParserService parserService;

	@InjectMocks
	private ElasticSearchServiceImpl service;

	private static MockedStatic<LogManager> logManagerMock;

	@BeforeAll
	static void initLoggerMock() {
		logManagerMock = mockStatic(LogManager.class);
		Logger mockLogger = mock(Logger.class);

		logManagerMock.when(() -> LogManager.getLogger(any(Class.class))).thenReturn(mockLogger);
	}

	@BeforeEach
	void setup() throws Exception {
		service = new ElasticSearchServiceImpl();

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("parserService");
		field.setAccessible(true);
		field.set(service, parserService);
	}

	@AfterAll
	static void closeLoggerMock() {
		logManagerMock.close();
	}

	@Test
	void testCompareJsonWithString() {

		Map<String, Object> doc = Map.of("status", "error");

		when(parserService.evaluateJsonAgainstQuery(anyString(), anyMap())).thenReturn(true);

		Boolean result = service.compareJsonWithString(doc, "status:error");

		assertTrue(result);
	}

	@Test
	void testBuildConditionQuery_allConditions() throws Exception {

		Method method = ElasticSearchServiceImpl.class.getDeclaredMethod("buildConditionQuery",
				ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();

		List<String> fields = List.of("contains:message", "equals:status", "not_contains:errorText", "not_equals:code",
				"matches:description", "does_not_matches:reason", "greater_than_or_equals:count",
				"less_than_or_equals:count", "greater_than:count", "less_than:count", "exists:userId",
				"randomFieldName");

		for (String field : fields) {
			filter.setField(field);
			filter.setValue("10");

			Object query = method.invoke(service, filter);

			assertNotNull(query, "Query should not be null for field: " + field);
		}
	}

	@Test
	void testBuildGroupQuery_reflection() throws Exception {

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("equals:status");
		filter.setValue("error");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.AND);
		group.setFilters(List.of(filter));
		group.setGroups(List.of(new ElasticSearchFilterGroupDTO()));

		Method method = ElasticSearchServiceImpl.class.getDeclaredMethod("buildGroupQuery",
				ElasticSearchFilterGroupDTO.class);

		method.setAccessible(true);

		Object query = method.invoke(service, group);

		assertNotNull(query);
	}

	@Test
	void testBuildQuery_reflection() throws Exception {

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("contains:message");
		filter.setValue("fail");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.OR);
		group.setFilters(List.of(filter));

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setFilters(List.of(group));

		Method method = ElasticSearchServiceImpl.class.getDeclaredMethod("buildQuery", ElasticSearchDTO.class,
				String.class, String.class);

		method.setAccessible(true);

		Object query = method.invoke(service, dto, "", "");

		assertNotNull(query);
	}

	@Test
	void testGetAllIndexNames_reflection() throws Exception {

		Method method = ElasticSearchServiceImpl.class.getDeclaredMethod("getAllIndexNames", Set.class);

		method.setAccessible(true);

		String result = (String) method.invoke(service, Set.of("IDX1", "IDX2"));
	}

	@Test
	void testSearchAllData_multiplePages() throws Exception {

		ElasticSearchServiceImpl spyService = spy(service);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));

		SearchHit hit1 = mock(SearchHit.class);
		lenient().when(hit1.getSortValues()).thenReturn(new Object[] { "KEY_1" });

		SearchHits hitsPage1 = mock(SearchHits.class);
		when(hitsPage1.getHits()).thenReturn(new SearchHit[] { hit1 });

		SearchResponse response1 = mock(SearchResponse.class);
		when(response1.getHits()).thenReturn(hitsPage1);

		AfterKeySearchResponseDTO page1 = new AfterKeySearchResponseDTO(response1, "KEY_1");

		SearchHit hit2 = mock(SearchHit.class);
		lenient().when(hit2.getSortValues()).thenReturn(new Object[] { "KEY_2" });

		SearchHits hitsPage2 = mock(SearchHits.class);
		when(hitsPage2.getHits()).thenReturn(new SearchHit[] { hit2 });

		SearchResponse response2 = mock(SearchResponse.class);
		when(response2.getHits()).thenReturn(hitsPage2);

		AfterKeySearchResponseDTO page2 = new AfterKeySearchResponseDTO(response2, null);

		doReturn(page1).doReturn(page2).when(spyService).searchWithSearchAfter(any(), any());

		SearchResponse finalResponse = spyService.searchAllData(dto);

		assertNotNull(finalResponse);
		assertNotNull(finalResponse.getHits());
		assertEquals(2, finalResponse.getHits().getHits().length);
	}

	@Test
	void testSearchWithSearchAfter_success() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs-index"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText("error");
		dto.setStartTime(0);
		dto.setEndTime(0);

		SearchHit hit = mock(SearchHit.class);
		when(hit.getSortValues()).thenReturn(new Object[] { "NEXT_KEY" });

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(hits);

		when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, "PREV_KEY");

		assertNotNull(result);
		assertNotNull(result.getSearchResponse());
		assertEquals("NEXT_KEY", result.getSearchAfterKey());
	}

	@Test
	void testSearchV2_queryStringBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		ParserService parserService = mock(ParserService.class);
		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field parserField = ElasticSearchServiceImpl.class.getDeclaredField("parserService");
		parserField.setAccessible(true);
		parserField.set(service, parserService);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchV2DTO dto = new ElasticSearchV2DTO();
		dto.setDateLakeIndexNames(Set.of("logs-index"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText("");
		dto.setQueryInStringFormat("status:error");
		dto.setStartTime(0);
		dto.setEndTime(0);

		when(parserService.queryStringParser(anyString())).thenReturn(QueryBuilders.matchAllQuery());

		SearchHits hits = mock(SearchHits.class);
		lenient().when(hits.getHits()).thenReturn(new SearchHit[0]);

		SearchResponse mockResponse = mock(SearchResponse.class);
		lenient().when(mockResponse.getHits()).thenReturn(hits);

		when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse response = service.searchV2(dto);

		assertNotNull(response);
		verify(parserService).queryStringParser("status:error");
	}

	@Test
	void testSearch_searchTextBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs-index"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText("error");
		dto.setStartTime(0);
		dto.setEndTime(0);

		SearchHits hits = mock(SearchHits.class);
		lenient().when(hits.getHits()).thenReturn(new SearchHit[0]);

		SearchResponse mockResponse = mock(SearchResponse.class);
		lenient().when(mockResponse.getHits()).thenReturn(hits);

		when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse response = service.search(dto);

		assertNotNull(response);
		verify(mockClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testSearch_filtersBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("equals:status");
		filter.setValue("error");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setFilters(List.of(filter));
		group.setLogical(LogicalEnum.AND);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs-index"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText(null);
		dto.setFilters(null);
		dto.setStartTime(0);
		dto.setEndTime(0);

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse response = service.search(dto);

		assertNotNull(response);
	}

	@Test
	void testSearch_defaultBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs-index"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText(null);
		dto.setFilters(null);
		dto.setStartTime(0);
		dto.setEndTime(0);

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse response = service.search(dto);

		assertNotNull(response);
	}

	@Test
	void testSearch_filtersBranch_real() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("equals:status");
		filter.setValue("error");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.AND);
		group.setFilters(List.of(filter));

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setFilters(List.of(group));
		dto.setPage(0);
		dto.setSize(10);
		dto.setStartTime(0);
		dto.setEndTime(0);

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse result = service.search(dto);

		assertNotNull(result);
	}

	@Test
	void testSearch_withLogIdsAndTimeRange() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setLogIds(Set.of("LOG123"));
		dto.setStartTime(1000L);
		dto.setEndTime(2000L);

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse result = service.search(dto);

		assertNotNull(result);
	}

	@Test
	void testSearch_indicesEmpty_returnsNull() {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of());
		dto.setDateWarehouseIndexNames(Set.of());

		SearchResponse result = service.search(dto);

		assertEquals(null, result);
	}

	@Test
	void testSearch_exceptionThrown() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenThrow(new RuntimeException("ES Down"));

		RuntimeException ex = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
				() -> service.search(dto));

		assertTrue(ex.getMessage().contains("ES Down"));
	}

	@Test
	void testSearchV2_searchTextBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchV2DTO dto = new ElasticSearchV2DTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText("error");
		dto.setQueryInStringFormat("");

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse result = service.searchV2(dto);

		assertNotNull(result);
	}

	@Test
	void testSearchV2_defaultBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field clientField = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		clientField.setAccessible(true);
		clientField.set(service, mockClient);

		ElasticSearchV2DTO dto = new ElasticSearchV2DTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(10);
		dto.setSearchText("");
		dto.setQueryInStringFormat("");
		dto.setStartTime(1000L);
		dto.setEndTime(2000L);

		SearchResponse mockResponse = mock(SearchResponse.class);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		SearchResponse result = service.searchV2(dto);

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_emptyHits() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[0]);

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, null);

		assertNotNull(result);
		assertEquals(null, result.getSearchAfterKey());
	}

	@Test
	void testSearchAllData_singlePageExit() throws Exception {

		ElasticSearchServiceImpl spyService = spy(new ElasticSearchServiceImpl());

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[0]);

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		AfterKeySearchResponseDTO page = new AfterKeySearchResponseDTO(response, null);

		doReturn(page).when(spyService).searchWithSearchAfter(any(), any());

		SearchResponse result = spyService.searchAllData(dto);

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_useSearchAfterBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setPage(0);
		dto.setSize(0);
		dto.setSearchText("error");

		SearchHit hit = mock(SearchHit.class);
		when(hit.getSortValues()).thenReturn(new Object[] { "NEXT" });

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, "KEY");

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_filtersBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("equals:status");
		filter.setValue("error");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.AND);
		group.setFilters(List.of(filter));

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setFilters(List.of(group));
		dto.setDateWarehouseIndexNames(Set.of());

		SearchResponse response = mock(SearchResponse.class);

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[0]);
		when(response.getHits()).thenReturn(hits);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, null);

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_searchTextWithLogIds() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setSearchText("error");
		dto.setLogIds(Set.of("LOG1"));

		SearchResponse response = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[0]);
		when(response.getHits()).thenReturn(hits);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, null);

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_timeRangeBranch() throws Exception {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		RestHighLevelClient mockClient = mock(RestHighLevelClient.class);

		Field field = ElasticSearchServiceImpl.class.getDeclaredField("restHighLevelClient");
		field.setAccessible(true);
		field.set(service, mockClient);

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of("logs"));
		dto.setDateWarehouseIndexNames(Set.of());
		dto.setStartTime(1000L);
		dto.setEndTime(2000L);

		SearchResponse response = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[0]);
		when(response.getHits()).thenReturn(hits);

		when(mockClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, null);

		assertNotNull(result);
	}

	@Test
	void testSearchWithSearchAfter_indicesEmpty_returnsNull() {

		ElasticSearchServiceImpl service = new ElasticSearchServiceImpl();

		ElasticSearchDTO dto = new ElasticSearchDTO();
		dto.setDateLakeIndexNames(Set.of());
		dto.setDateWarehouseIndexNames(Set.of());

		AfterKeySearchResponseDTO result = service.searchWithSearchAfter(dto, null);

		assertEquals(null, result);
	}

}
