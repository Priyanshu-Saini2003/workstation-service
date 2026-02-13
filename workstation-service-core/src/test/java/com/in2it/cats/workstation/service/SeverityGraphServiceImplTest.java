package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;

import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.serviceImpl.SeverityGraphServiceImpl;

@ExtendWith(MockitoExtension.class)
class SeverityGraphServiceImplTest {

	@InjectMocks
	private SeverityGraphServiceImpl service;

	@Mock
	private RestHighLevelClient restHighLevelClient;

	@Test
	void getAllSeverityCount_success() throws Exception {

		List<String> indexIds = List.of("DL_LOGS", "DW_LOGS");

		Terms.Bucket highBucket = mock(Terms.Bucket.class);
		when(highBucket.getKeyAsString()).thenReturn("HIGH");
		when(highBucket.getDocCount()).thenReturn(30L);

		Terms.Bucket lowBucket = mock(Terms.Bucket.class);
		when(lowBucket.getKeyAsString()).thenReturn("LOW");
		when(lowBucket.getDocCount()).thenReturn(70L);

		Terms termsAgg = mock(Terms.class);
		when(termsAgg.getBuckets()).thenReturn((List) List.of(highBucket, lowBucket));

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("severity_count")).thenReturn(termsAgg);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
				.thenReturn(searchResponse);

		ResponseDTO response = service.getAllSeverityCount(indexIds);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());

		List<Map<String, Object>> result = (List<Map<String, Object>>) response.getData();
		assertEquals(2, result.size());

		assertEquals("HIGH", result.get(0).get(Constants.VALUE));
		assertEquals(30L, result.get(0).get(Constants.TOTAL_COUNT));
		assertTrue(result.get(0).get(Constants.PERCENTAGE).toString().contains("%"));
	}

	@Test
	void getAllSeverityCount_emptyBuckets() throws Exception {

		Terms termsAgg = mock(Terms.class);
		when(termsAgg.getBuckets()).thenReturn(List.of());

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("severity_count")).thenReturn(termsAgg);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(), any())).thenReturn(searchResponse);

		ResponseDTO response = service.getAllSeverityCount(List.of("dl_logs"));

		assertTrue(response.isSuccess());
		List<?> result = (List<?>) response.getData();
		assertTrue(result.isEmpty());
	}

	@Test
	void getAllSeverityCount_exception() throws Exception {

		when(restHighLevelClient.search(any(), any())).thenThrow(new RuntimeException("ES failure"));

		assertThrows(CatsCustomException.class, () -> {
			service.getAllSeverityCount(List.of("dl_logs"));
		});
	}

	@Test
	void getAllSeverityCount_singleBucket() throws Exception {

		Terms.Bucket criticalBucket = mock(Terms.Bucket.class);
		when(criticalBucket.getKeyAsString()).thenReturn("CRITICAL");
		when(criticalBucket.getDocCount()).thenReturn(100L);

		Terms termsAgg = mock(Terms.class);
		when(termsAgg.getBuckets()).thenReturn((List) List.of(criticalBucket)); 

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("severity_count")).thenReturn(termsAgg);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(), any())).thenReturn(searchResponse);

		ResponseDTO response = service.getAllSeverityCount(List.of("dw_logs"));

		List<Map<String, Object>> result = (List<Map<String, Object>>) response.getData();

		assertEquals(1, result.size());
		assertEquals("CRITICAL", result.get(0).get(Constants.VALUE));
		assertEquals("100.000%", result.get(0).get(Constants.PERCENTAGE));
	}
}
