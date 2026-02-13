package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.serviceImpl.ElasticServiceImpl;

@ExtendWith(MockitoExtension.class)
public class ElasticServiceImplTest {
	@Spy
	@InjectMocks
	private ElasticServiceImpl elasticServiceImpl;
	@Mock
	RestHighLevelClient restHighLevelClient;
	@Mock
	WorkStationService workStationService;
	@Mock
	private SimpMessagingTemplate messagingTemplate;

	@Test
	void testGetLiveData() throws Exception {

		ElasticDTO dto = new ElasticDTO();
		dto.setDateWarehouseIndexNames(Set.of("data-ware-1"));
		dto.setDateLakeIndexNames(Set.of("data-lake-index"));
		dto.setDataLake(Set.of("data-lake"));
		dto.setDataWarehouse(Set.of("data-ware-house"));
		dto.setStartTime(120000);
		SearchResponse response = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		when(response.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(response);
		String destination = "/topic/notifications/" + "userId" + "/" + "sessionId";
		Map<String, List<Map<String, Object>>> extracted = new HashMap<>();
		extracted.put("key", List.of(Map.of("message", "test")));

		doReturn(extracted).when(elasticServiceImpl).extractDataFromSearchResponse(any(SearchResponse.class));

		when(workStationService.getDataBySourceIdForGraphicalRepresentation(any(), eq(30))).thenReturn(List.of());
		doNothing().when(elasticServiceImpl).notifyClients(anyString(), anyString(), any());

		elasticServiceImpl.getLiveData(dto, "userId", "sessionId");

		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));

		ElasticSearchFilterGroupDTO elasticdto = new ElasticSearchFilterGroupDTO();
		ElasticSearchFilterGroupDTO elasticdto2 = new ElasticSearchFilterGroupDTO();
		elasticdto2.setLogical(LogicalEnum.AND);
		elasticdto.setLogical(LogicalEnum.AND);

		elasticdto.setGroups(List.of(elasticdto2));
		dto.setFilters(List.of(elasticdto));

		elasticServiceImpl.getLiveData(dto, "userId", "sessionId");

	}

	@Test
	void testExtractDataFromSearchResponse() {

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);

		SearchHit hit1 = mock(SearchHit.class);
		Map<String, Object> sourceMap1 = new HashMap<>();
		sourceMap1.put("logid", "LOG001");
		sourceMap1.put("timestamp", "2024-01-20T10:15:30");
		sourceMap1.put("message", "Warehouse log message");

		when(hit1.getSourceAsMap()).thenReturn(sourceMap1);
		when(hit1.getIndex()).thenReturn("dw_index_01");

		SearchHit hit2 = mock(SearchHit.class);
		Map<String, Object> sourceMap2 = new HashMap<>();
		sourceMap2.put("logid", "LOG002");
		sourceMap2.put("timestamp", "2024-01-20T12:30:00");
		sourceMap2.put("message", "Data lake log message");

		when(hit2.getSourceAsMap()).thenReturn(sourceMap2);
		when(hit2.getIndex()).thenReturn("dl_index_01");

		SearchHit[] hitsArray = new SearchHit[] { hit1, hit2 };

		when(searchResponse.getHits()).thenReturn(searchHits);
		when(searchHits.getHits()).thenReturn(hitsArray);

		Map<String, List<Map<String, Object>>> result = elasticServiceImpl
				.extractDataFromSearchResponse(searchResponse);

		assertNotNull(result);

		assertTrue(result.containsKey("dataWarehouse"));
		assertTrue(result.containsKey("dataLake"));

		List<Map<String, Object>> warehouseList = result.get("dataWarehouse");
		assertEquals(1, warehouseList.size());
		assertEquals("LOG001", warehouseList.get(0).get("logId"));
		assertEquals("DW_INDEX_01", warehouseList.get(0).get("indexName"));

		List<Map<String, Object>> lakeList = result.get("dataLake");
		assertEquals(1, lakeList.size());
		assertEquals("LOG002", lakeList.get(0).get("logId"));
		assertEquals("DL_INDEX_01", lakeList.get(0).get("indexName"));
	}

	@Test
	void testBuildConditionQuery() throws Exception {
		ElasticSearchFilterDTO elasticdto = new ElasticSearchFilterDTO();
		elasticdto.setField("feild");
		elasticdto.setValue("value");
		Method method = ElasticServiceImpl.class.getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
		method.setAccessible(true);
		QueryBuilder reB1 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB1);

		elasticdto.setField("contains:feild");
		QueryBuilder reB2 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB2);
		
		
		elasticdto.setField("equals:feild");
		QueryBuilder reB3 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB3);
		
		elasticdto.setField("not_contains:feild");
		QueryBuilder reB4 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB4);
		
		elasticdto.setField("exists:feild");
		QueryBuilder reB5 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB5);
		
		elasticdto.setField("not_equals:feild");
		QueryBuilder reB6 = (QueryBuilder)	method.invoke(elasticServiceImpl, elasticdto);
		assertNotNull(reB6);

	}

	@Test
	void testNotifyClients() {

		String userId = "user123";
		String sessionId = "session456";

		Map<String, Object> message = new HashMap<>();
		message.put("status", "success");

		String expectedDestination = "/topic/notifications/" + userId + "/" + sessionId;

		elasticServiceImpl.notifyClients(userId, sessionId, message);

		verify(messagingTemplate, times(1)).convertAndSend(expectedDestination, message);
	}

}
