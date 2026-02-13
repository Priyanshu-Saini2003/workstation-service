package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.component.CryptoUtil;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;
import com.in2it.cats.workstation.serviceImpl.SocketServiceImpl;

@ExtendWith(MockitoExtension.class)
public class SocketServiceImplTest {
	@InjectMocks
	private SocketServiceImpl socketServiceImpl;
	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private CryptoUtil cryptoUtil;
	@Mock
	private WorkStationService workStationService;

	@Test
	void testGetLiveData_success() throws Exception {

		ElasticDTO dto = new ElasticDTO();
		ElasticSearchFilterGroupDTO elasticSearchFilterGroupDTO = new ElasticSearchFilterGroupDTO();
		elasticSearchFilterGroupDTO.setLogical(LogicalEnum.OR);

		dto.setFilters(List.of(elasticSearchFilterGroupDTO));
		dto.setStartTime(System.currentTimeMillis() - 10000);
		dto.setEndTime(System.currentTimeMillis());
		dto.setSearchText("error");
		dto.setGroup(false);
		dto.setHeaders(Map.of());

		dto.setDateLakeIndexNames(Set.of("dl_logs"));
		dto.setDateWarehouseIndexNames(Set.of("dw_logs"));

		SearchHit hit = mock(SearchHit.class);
		when(hit.getIndex()).thenReturn("DW-LOGS");
		when(hit.getSourceAsMap())
				.thenReturn(Map.of("logid", "LOG-1", "timestamp", "2025-01-01T10:00:00Z", "message", "error msg"));

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
 
		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(), any())).thenReturn(response);
		lenient().when(workStationService.getDataBySourceIdForGraphicalRepresentation(any(), anyInt()))
				.thenReturn(List.of());

		Map<String, Object> result = socketServiceImpl.getLiveData(dto, "room1");

		assertNotNull(result);
//		assertTrue(result.containsKey("rows"));
		assertTrue(result.containsKey("graph"));
	}

	@Test
	void testCreateGroupObject_reflection_success() throws Exception {

		ElasticSearchFilterDTO f1 = new ElasticSearchFilterDTO();
		f1.setLogical(LogicalEnum.AND);

		ElasticSearchFilterDTO f2 = new ElasticSearchFilterDTO();
		f2.setLogical(LogicalEnum.OR);

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setFilters(List.of(f1, f2));

		ElasticDTO dto = new ElasticDTO();
		dto.setFilters(List.of(group));

		Method method = SocketServiceImpl.class.getDeclaredMethod("createGroupObject", ElasticDTO.class);
		method.setAccessible(true);
		method.invoke(socketServiceImpl, dto);

		assertNotNull(dto.getFilters());
		assertEquals(1, dto.getFilters().size());
		assertNotNull(dto.getFilters().get(0).getGroups());
	}

	@Test
	void testBuildConditionQuery_contains_case() throws Exception {

		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("contains:message");
		filter.setValue("error");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
		assertTrue(query.toString().contains("message"));
	}

	@Test
	void testApplyLogicalOperator_AND() throws Exception {

		BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
		QueryBuilder matchQuery = QueryBuilders.matchQuery("message", "error");

		Method method = SocketServiceImpl.class.getDeclaredMethod("applyLogicalOperator", BoolQueryBuilder.class,
				LogicalEnum.class, QueryBuilder.class);
		method.setAccessible(true);

		method.invoke(socketServiceImpl, boolQuery, LogicalEnum.AND, matchQuery);

		assertTrue(boolQuery.toString().contains("must"));
	}

	@Test
	void testExtractUserResponse_success() throws Exception {

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getIndex()).thenReturn("DW-LOGS");
		when(hit1.getSourceAsMap())
				.thenReturn(Map.of("logid", "L1", "timestamp", "2025-01-01T10:00:00Z", "message", "warehouse msg"));

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getIndex()).thenReturn("DL-LOGS");
		when(hit2.getSourceAsMap())
				.thenReturn(Map.of("logid", "L2", "timestamp", "2025-01-01T11:00:00Z", "message", "lake msg"));

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);
		when(cryptoUtil.decryptFields(any(), any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

		Method method = SocketServiceImpl.class.getDeclaredMethod("extractUserResponse", SearchResponse.class);
		method.setAccessible(true);

		Map<String, List<Map<String, Object>>> result = (Map<String, List<Map<String, Object>>>) method
				.invoke(socketServiceImpl, response);
 
		assertTrue(result.containsKey("dataWarehouse"));
		assertTrue(result.containsKey("dataLake"));
	}

	@Test
	void testGetAllIndexNames_success() throws Exception {

		Set<String> indexSet = Set.of("DW_LOGS", "DL_LOGS");

		Method method = SocketServiceImpl.class.getDeclaredMethod("getAllIndexNames", Set.class);
		method.setAccessible(true);

		String result = (String) method.invoke(socketServiceImpl, indexSet);

		assertNotNull(result);
		assertTrue(result.contains("dw_logs"));
		assertTrue(result.contains("dl_logs"));
	}

	@Test
	void testBuildConditionQuery_contains() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("contains:message");
		filter.setValue("error");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
		assertTrue(query.toString().contains("message"));
	}

	@Test
	void testBuildConditionQuery_equals() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("equals:status");
		filter.setValue("200");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
	}

	@Test
	void testBuildConditionQuery_notEquals() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("not_equals:type");
		filter.setValue("debug");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
	}

	@Test
	void testBuildConditionQuery_exists() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("exists:logid");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
	}

	@Test
	void testBuildConditionQuery_rangeGreaterThan() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("greater_than:latency");
		filter.setValue("100");

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);

		assertNotNull(query);
	}

	@Test
	void testBuildGroupQuery() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("contains:message");
		filter.setValue("fail");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.AND);
		group.setFilters(List.of(filter));

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildGroupQuery", ElasticSearchFilterGroupDTO.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, group);

		assertNotNull(query);
	}

	@Test
	void testBuildQuery() throws Exception {
		ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
		filter.setField("contains:message");
		filter.setValue("error");

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setLogical(LogicalEnum.AND);
		group.setFilters(List.of(filter));

		ElasticDTO dto = new ElasticDTO();
		dto.setFilters(List.of(group));

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildQuery", ElasticDTO.class, String.class);
		method.setAccessible(true);

		QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, dto, "2024-01-01T00:00:00Z");

		assertNotNull(query);
	}

	@Test
	void testGetLiveData_exceptionHandled() throws Exception {

		ElasticDTO dto = new ElasticDTO();
		dto.setStartTime(System.currentTimeMillis() - 10000);
		dto.setEndTime(System.currentTimeMillis());
		dto.setDateLakeIndexNames(Set.of("dl_logs"));
		dto.setDateWarehouseIndexNames(Set.of("dw_logs"));
		dto.setHeaders(Map.of());

		when(restHighLevelClient.search(any(), any())).thenThrow(new RuntimeException("ES Down"));

		Map<String, Object> result = socketServiceImpl.getLiveData(dto, "roomX");

		assertNotNull(result);
//		assertTrue(result.containsKey("rows"));
		assertTrue(result.containsKey("graph"));
	}

	@Test
	void testBuildConditionQuery_allBranches() throws Exception {

		String[] fields = { "not_contains:msg", "matches:msg", "does_not_matches:msg", "less_than:latency",
				"less_than_or_equals:latency", "greater_than_or_equals:latency" };

		Method method = SocketServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);

		for (String field : fields) {
			ElasticSearchFilterDTO filter = new ElasticSearchFilterDTO();
			filter.setField(field);
			filter.setValue("100");

			QueryBuilder query = (QueryBuilder) method.invoke(socketServiceImpl, filter);
			assertNotNull(query);
		}
	}

	@Test
	void testApplyLogicalOperator_OR_NOT() throws Exception {

		BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
		QueryBuilder q = QueryBuilders.matchQuery("msg", "err");

		Method method = SocketServiceImpl.class.getDeclaredMethod("applyLogicalOperator", BoolQueryBuilder.class,
				LogicalEnum.class, QueryBuilder.class);
		method.setAccessible(true);

		method.invoke(socketServiceImpl, boolQuery, LogicalEnum.OR, q);
		method.invoke(socketServiceImpl, boolQuery, LogicalEnum.NOT, q);

		assertNotNull(boolQuery);
	}

	@Test
	void testExtractUserResponse_timestampWithoutZ() throws Exception {

		SearchHit hit = mock(SearchHit.class);
		when(hit.getIndex()).thenReturn("DL-LOGS");
		when(hit.getSourceAsMap())
				.thenReturn(Map.of("logid", "L3", "timestamp", "2025-01-01T10:00:00", "message", "test"));

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		Method method = SocketServiceImpl.class.getDeclaredMethod("extractUserResponse", SearchResponse.class);
		method.setAccessible(true);

		Map<String, List<Map<String, Object>>> result = (Map<String, List<Map<String, Object>>>) method
				.invoke(socketServiceImpl, response);

		assertTrue(result.containsKey("dataLake"));
	} 

	
	@Test
    void testGetPaginatedLogs_success() throws Exception {

        ElasticDTO dto = new ElasticDTO();
        dto.setStartTime(System.currentTimeMillis() - 10000);
        dto.setEndTime(System.currentTimeMillis());
        dto.setPage(0);
        dto.setSize(10);
        dto.setSearchText("test");
        dto.setDateLakeIndexNames(Set.of("lake1"));
        dto.setDateWarehouseIndexNames(Set.of("wh1"));
        dto.setHeaders(Map.of("key",Set.of("key")));  
        ElasticSearchFilterGroupDTO dFilterGroupDTO = new ElasticSearchFilterGroupDTO();
        dFilterGroupDTO.setLogical(LogicalEnum.OR);
        dto.setFilters(List.of(dFilterGroupDTO));

     
        SearchHit hit = mock(SearchHit.class);
        SearchHits hits = mock(SearchHits.class);

        TotalHits totalHits = new TotalHits(5L, TotalHits.Relation.EQUAL_TO);

       lenient(). when(hits.getTotalHits()).thenReturn(totalHits);

        SearchResponse searchResponse = mock(SearchResponse.class);
        lenient().  when(searchResponse.getHits()).thenReturn(hits);

       lenient(). when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        Map<String, List<Map<String, Object>>> extracted = new HashMap<>();
        extracted.put("data", List.of(Map.of("msg", "test")));
        SocketServiceImpl spyImpl = Mockito.spy(SocketServiceImpl.class);
       lenient(). doReturn(extracted)
                .when(spyImpl).extractDataFromSearchResponse(any());
       
        
        Map<String, Object> result = spyImpl.getPaginatedLogs(dto);

   
        assertNotNull(result);
    }
	
	@Test
	void testGetLiveData_coverHeadersAndGraphBlock() throws Exception {

	    ElasticDTO dto = new ElasticDTO();
	    dto.setStartTime(System.currentTimeMillis() - 10000);
	    dto.setEndTime(System.currentTimeMillis());
	    dto.setGroup(false);

	    dto.setDateLakeIndexNames(Set.of("lake1"));
	    dto.setDateWarehouseIndexNames(Set.of("wh1"));

	    dto.setDataLake(Set.of("dl1"));
	    dto.setDataWarehouse(Set.of("dw1"));

	    Map<String, Set<String>> headers = new HashMap<>();
	    headers.put("host", Set.of("server1"));
	    dto.setHeaders(headers);

	    SocketServiceImpl spyImpl = Mockito.spy(socketServiceImpl);
	   
	 

	    SearchHits searchHits = mock(SearchHits.class);
	    SearchResponse searchResponse = mock(SearchResponse.class);
	    lenient(). when(searchResponse.getHits()).thenReturn(searchHits);

	    lenient(). when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(searchResponse);

	    Map<String, List<Map<String, Object>>> extractedMap = new HashMap<>();
	    extractedMap.put("rows", List.of(Map.of("k", "v")));

	    lenient(). doReturn(extractedMap)
	            .when(spyImpl)
	            .extractDataFromSearchResponse(any(SearchResponse.class));

	    lenient(). when(workStationService.getDataBySourceIdForGraphicalRepresentation(any(), eq(30)))
	            .thenReturn(List.of(new GraphDetailsDTO()));

	    Map<String, Object> result = 
	    		spyImpl.getLiveData(dto, "room1");

	    assertNotNull(result);
	    assertTrue(result.containsKey("graph"));
	}

	@Test
	void testGetPaginatedLogs_coverRedBlock() throws Exception {

	    ElasticDTO dto = new ElasticDTO();
	    dto.setStartTime(System.currentTimeMillis()-10000);
	    dto.setEndTime(System.currentTimeMillis());
	    dto.setPage(0);
	    dto.setSize(10);

	    dto.setDateLakeIndexNames(Set.of("lake1"));
	    dto.setDateWarehouseIndexNames(Set.of("wh1"));

	    Map<String,Set<String>> headers = new HashMap<>();
	    headers.put("host",Set.of("server1"));
	    dto.setHeaders(headers);

	    SocketServiceImpl spyService = Mockito.spy(socketServiceImpl);

	    SearchHits hits = mock(SearchHits.class);
	    SearchResponse searchResponse = mock(SearchResponse.class);

	    TotalHits totalHits = new TotalHits(5, TotalHits.Relation.EQUAL_TO);

	    when(searchResponse.getHits()).thenReturn(hits);
	    when(hits.getTotalHits()).thenReturn(totalHits);

	    when(restHighLevelClient.search(any(), any()))
	            .thenReturn(searchResponse);

	    Map<String,List<Map<String,Object>>> extracted = new HashMap<>();
	    extracted.put("rows", List.of(Map.of("a","b")));

	    doReturn(extracted)
	            .when(spyService)
	            .extractDataFromSearchResponse(any());

	    Map<String,Object> result = spyService.getPaginatedLogs(dto);

	    assertTrue(result.containsKey("rows"));
	    
	}

	
}
