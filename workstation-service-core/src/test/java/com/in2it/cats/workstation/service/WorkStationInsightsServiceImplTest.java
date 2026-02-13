package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.entity.PipelineEntity;
import com.in2it.cats.workstation.entity.SourceConnector;
import com.in2it.cats.workstation.entity.WarehouseIndexSet;
import com.in2it.cats.workstation.model.DocCountOnConnectionDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;
import com.in2it.cats.workstation.model.LogsGraphRequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.repository.PipelineRepository;
import com.in2it.cats.workstation.repository.SourceConnectorRepo;
import com.in2it.cats.workstation.repository.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.serviceImpl.WorkStationInsightsServiceImpl;

@ExtendWith(MockitoExtension.class)
class WorkStationInsightsServiceImplTest {

	@InjectMocks
	private WorkStationInsightsServiceImpl service;

	@Mock
	private RestHighLevelClient restHighLevelClient;

	@Mock
	private PipelineRepository pipelineRepository;

	@Mock
	private SourceConnectorRepo connectionRepository;

	@Mock
	private WarehouseIndexSetRepository warehouseRepository;

	@Test
	void getDataOnConnection_success_dataLake() throws Exception {

		DocCountOnConnectionDTO dto = new DocCountOnConnectionDTO();
		dto.setIndices(List.of("dl_index"));

		CountResponse countResponse = mock(CountResponse.class);
		when(countResponse.getCount()).thenReturn(100L);

		when(restHighLevelClient.count(any(CountRequest.class), any())).thenReturn(countResponse);

		PipelineEntity pipeline = new PipelineEntity();
		pipeline.setConnectionId("conn-1");

		when(pipelineRepository.findByIndexName("dl_index")).thenReturn(List.of(pipeline));

		SourceConnector connector = new SourceConnector();
		connector.setConnectionName("AWS");

		when(connectionRepository.findByConnectionID("conn-1")).thenReturn(connector);

		ResponseDTO response = service.getDataOnConnection(dto);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
	}

	@Test
	void getDataOnConnection_success_dataWarehouse() throws Exception {

		DocCountOnConnectionDTO dto = new DocCountOnConnectionDTO();
		dto.setIndices(List.of("dw_index"));

		CountResponse countResponse = mock(CountResponse.class);
		when(countResponse.getCount()).thenReturn(50L);

		when(restHighLevelClient.count(any(), any())).thenReturn(countResponse);

		when(pipelineRepository.findByIndexName("dw_index")).thenReturn(List.of());

		WarehouseIndexSet warehouse = new WarehouseIndexSet();
		warehouse.setPipelineId("pipe-1");

		when(warehouseRepository.getbyAlias("dw_index")).thenReturn(List.of(warehouse));

		PipelineEntity pipeline = new PipelineEntity();
		pipeline.setConnectionId("conn-2");

		when(pipelineRepository.findByPipelineId("pipe-1")).thenReturn(pipeline);

		SourceConnector connector = new SourceConnector();
		connector.setConnectionName("Azure");

		when(connectionRepository.findByConnectionID("conn-2")).thenReturn(connector);

		ResponseDTO response = service.getDataOnConnection(dto);

		assertTrue(response.isSuccess());
	}

	@Test
	void getDataOnConnection_emptyIndices() throws Exception {
		DocCountOnConnectionDTO dto = new DocCountOnConnectionDTO();
		dto.setIndices(List.of());

		ResponseDTO response = service.getDataOnConnection(dto);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
	}

	@Test
	void getCurrentAndHistoricalLogs_dayBranch() {

		LogsGraphRequestDTO request = new LogsGraphRequestDTO();
		request.setType(Constants.DAY);
		request.setStartDate(System.currentTimeMillis());
		request.setIndexNames(List.of("dl_logs"));

		ResponseDTO response = service.getCurrentAndHistoricalLogs(request);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
	}

	@Test
	void getCurrentAndHistoricalLogs_weekBranch() {

		LogsGraphRequestDTO request = new LogsGraphRequestDTO();
		request.setType(Constants.WEEK);
		request.setStartDate(System.currentTimeMillis() - 604800000L);
		request.setEndDate(System.currentTimeMillis());
		request.setIndexNames(List.of("dw_logs"));

		ResponseDTO response = service.getCurrentAndHistoricalLogs(request);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
	}

	@Test
	void executeSearch_success() throws Exception {

		SearchRequest request = new SearchRequest("logs");

		SearchResponse searchResponse = mock(SearchResponse.class);
		Aggregations aggregations = mock(Aggregations.class);
		ParsedDateHistogram histogram = mock(ParsedDateHistogram.class);

		Histogram.Bucket bucket = mock(Histogram.Bucket.class);
		when(bucket.getKeyAsString()).thenReturn("2025-01-01T00:00:00Z");
		when(bucket.getDocCount()).thenReturn(5L);

		when(histogram.getBuckets()).thenReturn((List) List.of(bucket));
		when(aggregations.get("by_interval")).thenReturn(histogram);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(searchResponse);

		var method = WorkStationInsightsServiceImpl.class.getDeclaredMethod("executeSearch", SearchRequest.class);

		method.setAccessible(true);

		List<GraphDetailsDTO> result = (List<GraphDetailsDTO>) method.invoke(service, request);

		assertNotNull(result);
		assertEquals(1, result.size());
	}

	@Test
	void executeSearch_exceptionHandled() throws Exception {

		when(restHighLevelClient.search(any(), any())).thenThrow(new IOException("ES DOWN"));

		var method = WorkStationInsightsServiceImpl.class.getDeclaredMethod("executeSearch", SearchRequest.class);

		method.setAccessible(true);

		List<GraphDetailsDTO> result = (List<GraphDetailsDTO>) method.invoke(service, new SearchRequest("logs"));

		assertNotNull(result);
		assertTrue(result.isEmpty());
	}
}
