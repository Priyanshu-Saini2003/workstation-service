package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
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
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.MultiBucketsAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite.ParsedBucket;
import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.elastic.module.model.AfterKeySearchResponseDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;
import com.in2it.cats.workstation.entity.DataLakeCategoryMaster;
import com.in2it.cats.workstation.entity.DataWarehouseMaster;
import com.in2it.cats.workstation.entity.HeaderEntity;
import com.in2it.cats.workstation.entity.Indices;
import com.in2it.cats.workstation.entity.MappingOfIndexEntity;
import com.in2it.cats.workstation.entity.ProtocolEntity;
import com.in2it.cats.workstation.entity.SourceConnector;
import com.in2it.cats.workstation.entity.SubDomainEntity;
import com.in2it.cats.workstation.entity.TenantAdapterEntity;
import com.in2it.cats.workstation.entity.WarehouseIndexSet;
import com.in2it.cats.workstation.entity.WorkStationSearchQueryEntity;
import com.in2it.cats.workstation.enums.LogicalEnum;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.model.CountAndVolumeDTO;
import com.in2it.cats.workstation.model.DataLakeDTO;
import com.in2it.cats.workstation.model.DataLakeMasterDTO;
import com.in2it.cats.workstation.model.DataSuggetionDTO;
import com.in2it.cats.workstation.model.DataWareHouseDTO;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterDTO;
import com.in2it.cats.workstation.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;
import com.in2it.cats.workstation.model.GraphsSpecificDTO;
import com.in2it.cats.workstation.model.HeaderDTO;
import com.in2it.cats.workstation.model.HeaderSuggestionDTO;
import com.in2it.cats.workstation.model.LogDetailDTO;
import com.in2it.cats.workstation.model.LogIdDropDownDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.model.WorkStationSearchQueryDTO;
import com.in2it.cats.workstation.repository.AdapterRepository;
import com.in2it.cats.workstation.repository.DataLakeCategoryMasterRepository;
import com.in2it.cats.workstation.repository.DataWarehouseMasterRepository;
import com.in2it.cats.workstation.repository.HeaderRepository;
import com.in2it.cats.workstation.repository.MappingOfIndexRepository;
import com.in2it.cats.workstation.repository.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.repository.WorkStationRepository;
import com.in2it.cats.workstation.serviceImpl.WorkStationServiceImpl;

@ExtendWith(MockitoExtension.class)
public class WorkStationServiceImplTest {
	@Spy
	@InjectMocks
	private WorkStationServiceImpl workStationServiceImpl;

	@Mock
	private RestHighLevelClient restHighLevelClient;

	@Mock
	private ElasticSearchService elasticSearchService;

	@Mock
	private WorkStationRepository workStationRepository;

	@Mock
	private ObjectMapper objectMapper;

	@Mock
	private WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Mock
	private DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

	@Mock
	private DataWarehouseMasterRepository dataWarehouseMasterRepository;

	@Mock
	private MappingOfIndexRepository mappingOfIndexRepository;

	@Mock
	private HeaderRepository headerRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private IndicesClient indicesClient;
	@Mock
	AdapterRepository adapterRepository;

	@Test
	void testSaveSearchQuery_success() throws Exception {

		WorkStationSearchQueryDTO dto = new WorkStationSearchQueryDTO();
		dto.setQueryName("test-query");

		IndicesClient indicesClient = mock(IndicesClient.class);
		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		when(indicesClient.exists(any(GetIndexRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(true);

		SearchResponse mockSearchResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		when(hits.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));
		lenient().when(hits.getHits()).thenReturn(new SearchHit[0]);

		when(mockSearchResponse.getHits()).thenReturn(hits);
		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockSearchResponse);

		when(objectMapper.writeValueAsString(any())).thenReturn("{}");

		when(restHighLevelClient.index(any(), eq(RequestOptions.DEFAULT))).thenReturn(mock(IndexResponse.class));

		ResponseDTO response = workStationServiceImpl.saveSearchQuery(dto);

		assertTrue(response.isSuccess());
	}

	@Test
	void testGetDataBySourceIdForGraphicalRepresentation_success() throws Exception {
		GraphsSpecificDTO request = new GraphsSpecificDTO();

		request.setDataLakeIds(List.of("DL1"));
		request.setDateLakeIndexNames(List.of("index1"));
		request.setStartTime(150000);
		request.setEndTime(15000000);
		request.setKey("status");

		Integer interval = 5;

		SearchRequest mockSearchRequest = new SearchRequest("index1");

		List<SearchRequest> searchRequests = List.of(mockSearchRequest);

		List<GraphDetailsDTO> mockGraphResults = List.of(new GraphDetailsDTO());

		doReturn(searchRequests).when(workStationServiceImpl).createBatchSearchRequests(anyList(), anyLong(), anyLong(),
				anyString(), anyInt());

		List<GraphDetailsDTO> result = workStationServiceImpl.getDataBySourceIdForGraphicalRepresentation(request,
				interval);

		assertNotNull(result);

	}

	@Test
	void testCreateBatchSearchRequests_success() {

		List<String> indices = List.of("index1", "index2");

		long startTime = System.currentTimeMillis() - 600000;
		long endTime = System.currentTimeMillis();

		String key = "error";
		int interval = 10;

		List<SearchRequest> result = workStationServiceImpl.createBatchSearchRequests(indices, startTime, endTime, key,
				interval);

		assertNotNull(result);
		assertEquals(1, result.size());

		SearchRequest request = result.get(0);
		assertNotNull(request.source());
		assertNotNull(request.source().query());
		assertNotNull(request.source().aggregations());
	}

	@Test
	void testCreateBatchSearchRequests_endTimeZero() {

		List<String> indices = List.of("index1");

		long startTime = System.currentTimeMillis() - 600000;
		long endTime = 0L;

		String key = "warn";
		int interval = 5;

		List<SearchRequest> result = workStationServiceImpl.createBatchSearchRequests(indices, startTime, endTime, key,
				interval);

		assertNotNull(result);
		assertEquals(1, result.size());
	}

	@Test
	void testCreateBatchSearchRequests_withoutKey() {

		List<String> indices = List.of("index1");

		long startTime = System.currentTimeMillis() - 600000;
		long endTime = System.currentTimeMillis();

		List<SearchRequest> result = workStationServiceImpl.createBatchSearchRequests(indices, startTime, endTime, null,
				5);

		assertNotNull(result);
		assertEquals(1, result.size());
	}

	@Test
	void testCreateBatchSearchRequests_containsAggregation() {

		List<String> indices = List.of("index1");

		long startTime = System.currentTimeMillis() - 600000;
		long endTime = System.currentTimeMillis();

		List<SearchRequest> result = workStationServiceImpl.createBatchSearchRequests(indices, startTime, endTime,
				"error", 5);

		SearchSourceBuilder source = result.get(0).source();

		assertNotNull(source.aggregations());
		assertTrue(source.toString().contains("date_histogram"));
	}

	@Test
	void testCreateBatchSearchRequests_emptyIndices() {

		List<String> result = List.of();

		List<SearchRequest> requests = workStationServiceImpl.createBatchSearchRequests(result,
				System.currentTimeMillis(), 0L, null, 5);

		assertNotNull(requests);
		assertEquals(1, requests.size());
	}

	@Test
	void testGetDataWarehouseIndex_success() {

		DataWareHouseDTO dto = new DataWareHouseDTO();
		dto.setDataWareHouseIds(List.of("WH1"));

		DataWarehouseMaster master = new DataWarehouseMaster();
		master.setId("WH1");
		master.setTitle("Warehouse A");

		Indices mapping = new Indices();
		mapping.setAlias("index_one");

		WarehouseIndexSet set = new WarehouseIndexSet();
		set.setWarehouseId("WH1");
		set.setIndicesList(List.of(mapping));

		when(dataWarehouseMasterRepository.findAllById(dto.getDataWareHouseIds())).thenReturn(List.of(master));

		when(warehouseIndexSetRepository.findAllByWarehouseId(dto.getDataWareHouseIds())).thenReturn(List.of(set));

		ResponseDTO response = workStationServiceImpl.getDataWarehouseIndex(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertEquals(1, data.size());
	}

	@Test
	void testGetDataWarehouseIndex_noIndexSets() {

		DataWareHouseDTO dto = new DataWareHouseDTO();
		dto.setDataWareHouseIds(List.of("WH1"));

		DataWarehouseMaster master = new DataWarehouseMaster();
		master.setId("WH1");
		master.setTitle("Warehouse A");

		when(dataWarehouseMasterRepository.findAllById(dto.getDataWareHouseIds())).thenReturn(List.of(master));

		when(warehouseIndexSetRepository.findAllByWarehouseId(dto.getDataWareHouseIds())).thenReturn(List.of());

		ResponseDTO response = workStationServiceImpl.getDataWarehouseIndex(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertTrue(data.isEmpty());
	}

	@Test
	void testGetDataWarehouseIndex_emptyWarehouseList() {

		DataWareHouseDTO dto = new DataWareHouseDTO();
		dto.setDataWareHouseIds(List.of("WH1"));

		when(dataWarehouseMasterRepository.findAllById(dto.getDataWareHouseIds())).thenReturn(List.of());

		when(warehouseIndexSetRepository.findAllByWarehouseId(dto.getDataWareHouseIds())).thenReturn(List.of());

		ResponseDTO response = workStationServiceImpl.getDataWarehouseIndex(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertTrue(data.isEmpty());
	}

	@Test
	void testGetDataLakeIndexDropDown_success() {

		DataLakeDTO dto = new DataLakeDTO();
		dto.setDataLakeIds(List.of("DL1"));

		DataLakeCategoryMaster master = new DataLakeCategoryMaster();
		master.setId("DL1");
		master.setTitle("DataLake A");

		MappingOfIndexEntity.MappingIndexWithConnectionInfo map1 = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
		map1.setFriendlyName("index_one");

		MappingOfIndexEntity entity = new MappingOfIndexEntity();
		entity.setDataLakeId("DL1");
		entity.setMappingIndexWithConnectionInfo(List.of(map1));

		when(dataLakeCategoryMasterRepository.findAllById(dto.getDataLakeIds())).thenReturn(List.of(master));

		when(mappingOfIndexRepository.findByDataLakeIdInAndIsDeleted(dto.getDataLakeIds(), false))
				.thenReturn(List.of(entity));

		ResponseDTO response = workStationServiceImpl.getDataLakeIndexDropDown(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertEquals(1, data.size());
	}

	@Test
	void testGetDataLakeIndexDropDown_ignoreNullFriendlyNames() {

		DataLakeDTO dto = new DataLakeDTO();
		dto.setDataLakeIds(List.of("DL1"));

		DataLakeCategoryMaster master = new DataLakeCategoryMaster();
		master.setId("DL1");
		master.setTitle("DataLake A");

		MappingOfIndexEntity.MappingIndexWithConnectionInfo map1 = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
		map1.setFriendlyName(null);

		MappingOfIndexEntity entity = new MappingOfIndexEntity();
		entity.setDataLakeId("DL1");
		entity.setMappingIndexWithConnectionInfo(List.of(map1));

		when(dataLakeCategoryMasterRepository.findAllById(dto.getDataLakeIds())).thenReturn(List.of(master));

		when(mappingOfIndexRepository.findByDataLakeIdInAndIsDeleted(dto.getDataLakeIds(), false))
				.thenReturn(List.of(entity));

		ResponseDTO response = workStationServiceImpl.getDataLakeIndexDropDown(dto);

		assertTrue(response.isSuccess());

	}

	@Test
	void testGetAllWorkStation_success() throws Exception {

		IndicesClient indicesClient = mock(IndicesClient.class);
		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		when(indicesClient.exists(any(GetIndexRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(true);

		SearchResponse mockSearchResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
		when(hits.getTotalHits()).thenReturn(totalHits);

		SearchHit hit = mock(SearchHit.class);

		when(hit.getSourceAsString()).thenReturn("{\"queryName\":\"test\"}");

		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		when(mockSearchResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockSearchResponse);

		WorkStationSearchQueryEntity mockEntity = new WorkStationSearchQueryEntity();
		mockEntity.setQueryName("test");

		when(objectMapper.readValue(anyString(), eq(WorkStationSearchQueryEntity.class))).thenReturn(mockEntity);

		Map<String, Object> result = workStationServiceImpl.getAllWorkStation(0, 10, null);

		assertNotNull(result);
	}

	@Test
	void testDeleteWorkStation_success() throws Exception {

		String queryName = "testQuery";

		BulkByScrollResponse mockResponse = mock(BulkByScrollResponse.class);
		when(mockResponse.getDeleted()).thenReturn(1L);

		when(restHighLevelClient.deleteByQuery(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		String result = workStationServiceImpl.deleteWorkStation(queryName);

		assertNotNull(result);
		assertTrue(result.contains("Successfully deleted"));
	}

	@Test
	void testDeleteWorkStation_noDocumentFound_shouldThrow() throws Exception {

		String queryName = "missingQuery";

		BulkByScrollResponse mockResponse = mock(BulkByScrollResponse.class);
		when(mockResponse.getDeleted()).thenReturn(0L);

		when(restHighLevelClient.deleteByQuery(any(), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> workStationServiceImpl.deleteWorkStation(queryName));

		assertTrue(exception.getMessage().contains(Constants.WORKSTATION_IS_NULL));
	}

	@Test
	void testDeleteWorkStation_ioException_shouldThrow() throws Exception {

		String queryName = "testQuery";

		when(restHighLevelClient.deleteByQuery(any(), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("ES Failure"));

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> workStationServiceImpl.deleteWorkStation(queryName));

		assertTrue(exception.getMessage().contains(Constants.FAILED_ELASTICSEARCH));
	}

	@Test
	void testSearchV2_success_withData() {

		ElasticSearchV2DTO dto = new ElasticSearchV2DTO();

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));
		when(mockResponse.getHits()).thenReturn(hits);

		when(elasticSearchService.searchV2(dto)).thenReturn(mockResponse);

		Map<String, List<Map<String, Object>>> extracted = new HashMap<>();

		List<Map<String, Object>> rows = new ArrayList<>();
		rows.add(Map.of("name", "doc1"));
		rows.add(Map.of("name", "doc2"));

		extracted.put("key", rows);

		doReturn(extracted).when(workStationServiceImpl).extractDataFromSearchResponse(mockResponse);

		Map<String, Object> result = workStationServiceImpl.searchV2(dto);

		assertNotNull(result);
		assertEquals(2L, result.get("total_count"));

		List<?> resultRows = (List<?>) result.get("rows");
		assertEquals(2, resultRows.size());
	}

	@Test
	void testSearch_success_withGraph() {

		ElasticDTO dto = new ElasticDTO();
		dto.setGroup(false);
		dto.setDataLake(Set.of("DL1"));
		dto.setDataWarehouse(Set.of("WH1"));
		dto.setDateLakeIndexNames(Set.of("idx1"));
		dto.setDateWarehouseIndexNames(Set.of("idx2"));
		dto.setStartTime(1000L);
		dto.setEndTime(2000L);

		ElasticSearchDTO mapped = new ElasticSearchDTO();
		when(mapper.map(dto, ElasticSearchDTO.class)).thenReturn(mapped);

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));
		when(mockResponse.getHits()).thenReturn(hits);

		when(elasticSearchService.search(mapped)).thenReturn(mockResponse);

		Map<String, List<Map<String, Object>>> extracted = new HashMap<>();
		extracted.put("key", List.of(Map.of("name", "doc1"), Map.of("name", "doc2")));

		doReturn(extracted).when(workStationServiceImpl).extractDataFromSearchResponse(mockResponse);

		doReturn(List.of(new GraphDetailsDTO())).when(workStationServiceImpl)
				.getDataBySourceIdForGraphicalRepresentation(any(), eq(30));

		Map<String, Object> result = workStationServiceImpl.search(dto);

		assertNotNull(result);
		assertEquals(2L, result.get("total_count"));

		List<?> rows = (List<?>) result.get("rows");
		assertEquals(2, rows.size());

		assertTrue(result.containsKey("graph"));
	}

	@Test
	void testGetDataLakeDropdown_success() {

		DataLakeCategoryMaster master1 = new DataLakeCategoryMaster();
		master1.setId("DL1");
		master1.setTitle("DataLake One");

		DataLakeCategoryMaster master2 = new DataLakeCategoryMaster();
		master2.setId("DL2");
		master2.setTitle("DataLake Two");

		when(dataLakeCategoryMasterRepository.findAll()).thenReturn(List.of(master1, master2));

		ResponseDTO response = workStationServiceImpl.getDataLakeDropdown();

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<DataLakeMasterDTO> result = (List<DataLakeMasterDTO>) response.getData();

		assertNotNull(result);
		assertEquals(2, result.size());

		assertEquals("DL1", result.get(0).getId());
		assertEquals("DataLake One", result.get(0).getName());

		assertEquals("DL2", result.get(1).getId());
		assertEquals("DataLake Two", result.get(1).getName());
	}

	@Test
	void testGetDataWareHouseMasterDropdown_success() {

		DataWarehouseMaster master1 = new DataWarehouseMaster();
		master1.setId("WH1");
		master1.setTitle("Warehouse One");

		DataWarehouseMaster master2 = new DataWarehouseMaster();
		master2.setId("WH2");
		master2.setTitle("Warehouse Two");

		when(dataWarehouseMasterRepository.findAll()).thenReturn(List.of(master1, master2));

		ResponseDTO response = workStationServiceImpl.getDataWareHouseMasterDropdown();

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<DataLakeMasterDTO> result = (List<DataLakeMasterDTO>) response.getData();

		assertNotNull(result);
		assertEquals(2, result.size());

		assertEquals("WH1", result.get(0).getId());
		assertEquals("Warehouse One", result.get(0).getName());

		assertEquals("WH2", result.get(1).getId());
		assertEquals("Warehouse Two", result.get(1).getName());
	}

	@Test
	void testGetUniqueName_unique_shouldReturnTrue() {

		Indices idx1 = new Indices();
		idx1.setAlias("index_one");

		WarehouseIndexSet set = new WarehouseIndexSet();
		set.setIndicesList(List.of(idx1));

		when(warehouseIndexSetRepository.findAll()).thenReturn(List.of(set));

		ResponseDTO response = workStationServiceImpl.getUniqueName("new_index");

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Boolean isUnique = (Boolean) response.getData();
		assertTrue(isUnique);
	}

	@Test
	void testGetAllLogId_success() throws Exception {

		LogIdDropDownDTO dto = new LogIdDropDownDTO();
		dto.setIndexIds(List.of("index1"));
		dto.setPage(0);
		dto.setSize(10);

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getSourceAsMap()).thenReturn(Map.of("logid", "LOG123"));

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getSourceAsMap()).thenReturn(Map.of("logid", "LOG456"));

		when(hits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });
		when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));

		when(mockResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getAllLogId(dto);

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(2L, data.get(Constants.TOTAL_COUNT));

		List<String> logIds = (List<String>) data.get("logids");
		assertEquals(2, logIds.size());
		assertTrue(logIds.contains("LOG123"));
		assertTrue(logIds.contains("LOG456"));
	}

	@Test
	void testGetAllLogId_emptyIndexList() {

		LogIdDropDownDTO dto = new LogIdDropDownDTO();
		dto.setIndexIds(List.of());

		ResponseDTO response = workStationServiceImpl.getAllLogId(dto);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(0, data.get(Constants.TOTAL_COUNT));
		assertTrue(((List<?>) data.get("logids")).isEmpty());
	}

	@Test
	void testGetLogData_success_singleHit() throws Exception {

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		SearchHit hit = mock(SearchHit.class);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("message", "Raw log message");
		sourceMap.put("level", "ERROR");

		when(hit.getSourceAsMap()).thenReturn(sourceMap);

		when(hits.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));

		when(hits.getAt(0)).thenReturn(hit);

		when(mockResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getLogData("index1", "LOG123");

		assertTrue(response.isSuccess());

		LogDetailDTO data = (LogDetailDTO) response.getData();

		assertEquals("Raw log message", data.getRawMessage());
		assertTrue(data.getExpandedLogs().containsKey("level"));
	}

	@Test
	void testGetLogData_zeroHits() throws Exception {

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		when(hits.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));

		when(mockResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getLogData("index1", "LOG123");

		assertTrue(response.isSuccess());

		Map<?, ?> result = (Map<?, ?>) response.getData();
		assertTrue(result.isEmpty());
	}

	@Test
	void testGetLogData_multipleHits_shouldThrow() throws Exception {

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);

		when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));

		when(mockResponse.getHits()).thenReturn(hits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		assertThrows(CatsCustomException.class, () -> {
			workStationServiceImpl.getLogData("index1", "LOG123");
		});
	}

	@Test
	void testGetLogData_ioException_shouldThrow() throws Exception {

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("ES down"));

		assertThrows(CatsCustomException.class, () -> {
			workStationServiceImpl.getLogData("index1", "LOG123");
		});
	}

	@Test
	void testGetHeaderSuggestion_emptyIndexIds() {

		HeaderSuggestionDTO dto = new HeaderSuggestionDTO();
		dto.setIndexIds(new ArrayList<>());

		ResponseDTO response = workStationServiceImpl.getHeaderSuggestion(dto);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(0, data.get(Constants.TOTAL_COUNT));
		assertTrue(((List<?>) data.get(Constants.HEADERS)).isEmpty());
	}

	@Test
	void testGetHeaderSuggestion_success() throws Exception {

		HeaderSuggestionDTO dto = new HeaderSuggestionDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setPage(0);
		dto.setSize(10);

		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetMappingsResponse mockResponse = mock(GetMappingsResponse.class);
		MappingMetadata mappingMetadata = mock(MappingMetadata.class);

		Map<String, Object> properties = new HashMap<>();
		properties.put("level", Map.of("type", "keyword"));
		properties.put("timestamp", Map.of("type", "date"));

		Map<String, Object> source = new HashMap<>();
		source.put(Constants.PROPERTIES, properties);

		when(mappingMetadata.getSourceAsMap()).thenReturn(source);

		Map<String, MappingMetadata> mappings = new HashMap<>();
		mappings.put("logs-index", mappingMetadata);

		when(mockResponse.mappings()).thenReturn(mappings);

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getHeaderSuggestion(dto);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		List<String> headers = (List<String>) data.get(Constants.HEADERS);

		assertTrue(headers.contains("level"));
		assertTrue(headers.contains("timestamp"));
		assertEquals(2, data.get(Constants.TOTAL_COUNT));
	}

	@Test
	void testGetHeaderSuggestion_filterByHeaderName() throws Exception {

		HeaderSuggestionDTO dto = new HeaderSuggestionDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setHeaderName("time");
		dto.setPage(0);
		dto.setSize(10);

		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetMappingsResponse mockResponse = mock(GetMappingsResponse.class);
		MappingMetadata mappingMetadata = mock(MappingMetadata.class);

		Map<String, Object> properties = new HashMap<>();
		properties.put("timestamp", Map.of("type", "date"));
		properties.put("level", Map.of("type", "keyword"));

		Map<String, Object> source = new HashMap<>();
		source.put(Constants.PROPERTIES, properties);

		when(mappingMetadata.getSourceAsMap()).thenReturn(source);

		when(mockResponse.mappings()).thenReturn(Map.of("logs-index", mappingMetadata));

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getHeaderSuggestion(dto);

		List<String> headers = (List<String>) ((Map<?, ?>) response.getData()).get(Constants.HEADERS);

		assertEquals(1, headers.size());
		assertEquals("timestamp", headers.get(0));
	}

	@Test
	void testGetHeaderSuggestion_pageOutOfRange() throws Exception {

		HeaderSuggestionDTO dto = new HeaderSuggestionDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setPage(5);
		dto.setSize(10);

		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetMappingsResponse mockResponse = mock(GetMappingsResponse.class);
		MappingMetadata mappingMetadata = mock(MappingMetadata.class);

		Map<String, Object> properties = new HashMap<>();
		properties.put("field1", Map.of("type", "keyword"));

		Map<String, Object> source = new HashMap<>();
		source.put(Constants.PROPERTIES, properties);

		when(mappingMetadata.getSourceAsMap()).thenReturn(source);

		when(mockResponse.mappings()).thenReturn(Map.of("logs-index", mappingMetadata));

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getHeaderSuggestion(dto);

		assertTrue(response.isSuccess());
	}

	@Test
	void testGetHeaderSuggestion_exceptionFallback() throws Exception {

		HeaderSuggestionDTO dto = new HeaderSuggestionDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setPage(0);
		dto.setSize(10);

		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT)))
				.thenThrow(new RuntimeException("ES error"));

		ResponseDTO response = workStationServiceImpl.getHeaderSuggestion(dto);

		Map<?, ?> data = (Map<?, ?>) response.getData();

		assertEquals(0, data.get(Constants.TOTAL_COUNT));
		assertTrue(((List<?>) data.get(Constants.HEADERS)).isEmpty());
	}

	@Test
	void testGetDataSuggestion_withValue_success() throws Exception {

		DataSuggetionDTO dto = new DataSuggetionDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setHeaderName("level");
		dto.setValue("err");
		dto.setPage(0);
		dto.setSize(10);

		SearchResponse mockResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getSourceAsMap()).thenReturn(Map.of("level", "ERROR"));

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getSourceAsMap()).thenReturn(Map.of("level", "ERROR"));

		SearchHit hit3 = mock(SearchHit.class);
		when(hit3.getSourceAsMap()).thenReturn(Map.of("level", "WARN"));

		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2, hit3 });
		when(mockResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		ResponseDTO response = workStationServiceImpl.getDataSuggestion(dto);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		List<String> values = (List<String>) data.get(Constants.HEADERS_VALUES);

		assertEquals(2, values.size());
		assertTrue(values.contains("ERROR"));
		assertTrue(values.contains("WARN"));
		assertEquals(2, data.get(Constants.TOTAL_COUNT));
	}

	@Test
	void testGetCountAndVolume_emptyIndexList_returnsEmptyResponse() {

		CountAndVolumeDTO dto = new CountAndVolumeDTO();
		dto.setIndexIds(new ArrayList<>());

		ResponseDTO response = workStationServiceImpl.getCountAndVolume(dto);

		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(0, data.get("count"));
		assertNull(data.get("afterKey"));
		assertTrue(((List<?>) data.get("group-data")).isEmpty());
	}

	@Test
	void testGetCountAndVolume_success() throws Exception {

		CountAndVolumeDTO dto = new CountAndVolumeDTO();
		dto.setIndexIds(List.of("logs-index"));
		dto.setHeaderName(List.of("level"));
		dto.setStartTime(System.currentTimeMillis() - 60000);
		dto.setEndTime(System.currentTimeMillis());
		dto.setSize(10);
		dto.setAfterKey(null);

		SearchResponse searchResponse = mock(SearchResponse.class);
		CountResponse countResponse = mock(CountResponse.class);
		when(countResponse.getCount()).thenReturn(100L);
		Aggregations aggregations = mock(Aggregations.class);
		ParsedComposite parsedComposite = mock(ParsedComposite.class);
		SearchHits hits = mock(SearchHits.class);
		TotalHits totalHits = new TotalHits(50, TotalHits.Relation.EQUAL_TO);

		when(searchResponse.getHits()).thenReturn(hits);
		when(hits.getTotalHits()).thenReturn(totalHits);

		when(searchResponse.getAggregations()).thenReturn(aggregations);
		when(aggregations.get(anyString())).thenReturn(parsedComposite);

		when(parsedComposite.getBuckets()).thenReturn(List.of());
		lenient().when(parsedComposite.afterKey()).thenReturn(null);

		when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, Object> fakeResult = new HashMap<>();
		fakeResult.put("count", 5);
		fakeResult.put("group-data", List.of());
		fakeResult.put("afterKey", null);

		ResponseDTO response = workStationServiceImpl.getCountAndVolume(dto);

		assertTrue(response.isSuccess());
	}

	@Test
	void testGetAllLogsData_success() throws Exception {

		List<String> logs = List.of("LOG123");
		int pageNumber = 0;
		int pageSize = 10;
		String searchMessage = "error";
		String startDate = String.valueOf(System.currentTimeMillis() - 600000);
		String endDate = String.valueOf(System.currentTimeMillis());

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits searchHits = mock(SearchHits.class);

		TotalHits totalHits = new TotalHits(2, TotalHits.Relation.EQUAL_TO);
		when(searchHits.getTotalHits()).thenReturn(totalHits);

		SearchHit hit1 = mock(SearchHit.class);
		Map<String, Object> source1 = Map.of("logid", "LOG123", "message", "error found");
		when(hit1.getSourceAsMap()).thenReturn(source1);

		SearchHit hit2 = mock(SearchHit.class);
		Map<String, Object> source2 = Map.of("logid", "LOG456", "message", "failure");
		when(hit2.getSourceAsMap()).thenReturn(source2);

		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = workStationServiceImpl.getAllLogsData(logs, pageNumber, pageSize, searchMessage,
				startDate, endDate);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(2, ((List<?>) data.get("log_id_info")).size());
		assertEquals(2L, data.get(Constants.TOTAL_COUNT));
	}

	@Test
	void testGetHeaderByModuleNameAndTableName_success() {

		String moduleName = "WORKSTATION";
		String tableName = "LOG_TABLE";

		HeaderEntity mockHeader = new HeaderEntity();
		mockHeader.setId("H1");
		mockHeader.setModuleName(moduleName);
		mockHeader.setTableName(tableName);

		HeaderDTO mockDTO = new HeaderDTO();
		mockDTO.setId("H1");

		when(headerRepository.findByModuleNameAndTableNameAllIgnoreCase(moduleName, tableName))
				.thenReturn(Optional.of(mockHeader));

		when(mapper.map(mockHeader, HeaderDTO.class)).thenReturn(mockDTO);

		HeaderDTO result = workStationServiceImpl.getHeaderByModuleNameAndTableName(moduleName, tableName);

		assertNotNull(result);
		assertEquals("H1", result.getId());
	}

	@Test
	void testGetLogsDataOfCountAndVolume_success() throws Exception {

		Map<String, Object> headerData = new HashMap<>();
		headerData.put("level", "ERROR");

		List<String> indexIds = List.of("logs-index");

		int pageNumber = 0;
		int pageSize = 10;
		String searchMessage = "failure";
		String startDate = String.valueOf(System.currentTimeMillis() - 60000);
		String endDate = String.valueOf(System.currentTimeMillis());

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		SearchHits hits = mock(SearchHits.class);
		TotalHits totalHits = new TotalHits(2, TotalHits.Relation.EQUAL_TO);

		when(searchResponse.getHits()).thenReturn(hits);
		when(hits.getTotalHits()).thenReturn(totalHits);

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);

		Map<String, Object> map1 = Map.of("message", "failure found", "level", "ERROR");
		Map<String, Object> map2 = Map.of("message", "failure again", "level", "ERROR");

		when(hit1.getSourceAsMap()).thenReturn(map1);
		when(hit2.getSourceAsMap()).thenReturn(map2);

		when(hits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

		ResponseDTO response = workStationServiceImpl.getLogsDataOfCountAndVolume(headerData, indexIds, pageNumber,
				pageSize, searchMessage, startDate, endDate);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertEquals(2L, data.get(Constants.TOTAL_COUNT));
		assertEquals(2, ((List<?>) data.get("log_id_info")).size());
	}

	@Test
	void testSearchWithSearchAfterKey_success() {

		ElasticSearchDTO dto = new ElasticSearchDTO();
		String afterKey = "abc123";

		AfterKeySearchResponseDTO mockAfterKeyResponse = mock(AfterKeySearchResponseDTO.class);
		SearchResponse mockSearchResponse = mock(SearchResponse.class);
		SearchHits mockHits = mock(SearchHits.class);

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);

		when(hit1.getSourceAsMap()).thenReturn(Map.of("message", "log1"));
		when(hit2.getSourceAsMap()).thenReturn(Map.of("message", "log2"));

		when(mockHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });
		when(mockSearchResponse.getHits()).thenReturn(mockHits);

		when(mockAfterKeyResponse.getSearchResponse()).thenReturn(mockSearchResponse);

		when(elasticSearchService.searchWithSearchAfter(dto, afterKey)).thenReturn(mockAfterKeyResponse);

		ResponseDTO response = workStationServiceImpl.searchWithSearchAfterKey(dto, afterKey);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertEquals(2, data.size());
	}

	@Test
	void testSearchAllData_success() {

		ElasticSearchDTO dto = new ElasticSearchDTO();

		SearchResponse mockSearchResponse = mock(SearchResponse.class);
		SearchHits mockHits = mock(SearchHits.class);

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);

		when(hit1.getSourceAsMap()).thenReturn(Map.of("field", "value1"));
		when(hit2.getSourceAsMap()).thenReturn(Map.of("field", "value2"));

		when(mockHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });
		when(mockSearchResponse.getHits()).thenReturn(mockHits);

		when(elasticSearchService.searchAllData(dto)).thenReturn(mockSearchResponse);

		ResponseDTO response = workStationServiceImpl.searchAllData(dto);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		List<?> data = (List<?>) response.getData();
		assertEquals(2, data.size());
	}

	@Test
	void testCompareJsonWithString_false() {

		Map<String, Object> doc = Map.of("name", "john");

		when(elasticSearchService.compareJsonWithString(doc, "doe")).thenReturn(false);

		Boolean result = workStationServiceImpl.compareJsonWithString(doc, "doe");

		assertFalse(result);
	}

	@Test
	void testCompareJsonWithString_true() {

		Map<String, Object> doc = Map.of("name", "john");

		when(elasticSearchService.compareJsonWithString(doc, "john")).thenReturn(true);

		Boolean result = workStationServiceImpl.compareJsonWithString(doc, "john");

		assertTrue(result);
	}

	@Test
	void testFetchLogDetails_usingReflection_success() throws Exception {

		SearchHit hit1 = mock(SearchHit.class);
		Map<String, Object> source1 = new HashMap<>();
		source1.put("logid", "LOG001");
		source1.put("timestamp", "2024-01-01T10:00:00");
		when(hit1.getSourceAsMap()).thenReturn(source1);

		SearchHit hit2 = mock(SearchHit.class);
		Map<String, Object> source2 = new HashMap<>();
		source2.put("logid", "LOG002");
		source2.put("timestamp", "2024-01-01T10:00:00");
		when(hit2.getSourceAsMap()).thenReturn(source2);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Map<String, Object> keyMap = new HashMap<>();
		keyMap.put("host", "server1");

		String startTime = "2024-01-01T00:00:00";
		String endTime = "2024-01-02T00:00:00";

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("fetchLogDetails", Map.class, String.class,
				String.class);
		method.setAccessible(true);

		Map<String, Object> result = (Map<String, Object>) method.invoke(workStationServiceImpl, keyMap, startTime,
				endTime);

		assertNotNull(result);

		Map<String, Integer> timestampCount = (Map<String, Integer>) result.get("timestampCount");

		assertNotNull(timestampCount);
		assertEquals(1, timestampCount.size());
		assertEquals(2, timestampCount.get("2024-01-01T10:00:00"));
	}

	@Test
	void testPopulateLogDetailWithConnector_usingReflection_success() throws Exception {

		LogDetailDTO logDetail = new LogDetailDTO();

		SourceConnector connector = mock(SourceConnector.class);
		when(connector.getConnectionID()).thenReturn("CONN-101");
		when(connector.getConnectionName()).thenReturn("Elastic Connector");
		when(connector.getAdapterId()).thenReturn("ADAPTER-001");

		ProtocolEntity protocol1 = mock(ProtocolEntity.class);
		ProtocolEntity protocol2 = mock(ProtocolEntity.class);
		when(protocol1.getProtocolName()).thenReturn("HTTP");
		when(protocol2.getProtocolName()).thenReturn("HTTPS");

		SubDomainEntity sub1 = mock(SubDomainEntity.class);
		SubDomainEntity sub2 = mock(SubDomainEntity.class);
		when(sub1.getSubDomainName()).thenReturn("auth");
		when(sub2.getSubDomainName()).thenReturn("billing");

		TenantAdapterEntity adapter = mock(TenantAdapterEntity.class);
		when(adapter.getAdapterName()).thenReturn("Elastic Adapter");
		when(adapter.getIcon()).thenReturn("elastic-icon.png");
		when(adapter.getProtocols()).thenReturn(List.of(protocol1, protocol2));
		when(adapter.getSubDomains()).thenReturn(List.of(sub1, sub2));

		when(adapterRepository.findById("ADAPTER-001")).thenReturn(Optional.of(adapter));

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("populateLogDetailWithConnector",
				LogDetailDTO.class, SourceConnector.class);
		method.setAccessible(true);

		method.invoke(workStationServiceImpl, logDetail, connector);

		assertEquals("CONN-101", logDetail.getConnectionId());
		assertEquals("Elastic Connector", logDetail.getConnectionName());
		assertEquals("Elastic Adapter", logDetail.getAdapterName());
		assertEquals("elastic-icon.png", logDetail.getAdapterIcon());

		assertNotNull(logDetail.getProtocols());
		assertEquals(2, logDetail.getProtocols().size());
		assertTrue(logDetail.getProtocols().contains("HTTP"));

		assertNotNull(logDetail.getSubDomains());
		assertEquals(2, logDetail.getSubDomains().size());
		assertTrue(logDetail.getSubDomains().contains("auth"));
	}

	@Test
	void testCreateGroupObject_usingReflection_success() throws Exception {

		ElasticSearchFilterDTO f1 = new ElasticSearchFilterDTO();
		f1.setLogical(LogicalEnum.AND);

		ElasticSearchFilterDTO f2 = new ElasticSearchFilterDTO();
		f2.setLogical(LogicalEnum.AND);

		ElasticSearchFilterDTO f3 = new ElasticSearchFilterDTO();
		f3.setLogical(LogicalEnum.OR);

		ElasticSearchFilterGroupDTO group = new ElasticSearchFilterGroupDTO();
		group.setFilters(List.of(f1, f2, f3));

		ElasticDTO elasticDTO = new ElasticDTO();
		elasticDTO.setFilters(List.of(group));

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("createGroupObject", ElasticDTO.class);
		method.setAccessible(true);

		method.invoke(workStationServiceImpl, elasticDTO);

		assertNotNull(elasticDTO.getFilters());
		assertEquals(1, elasticDTO.getFilters().size());

		ElasticSearchFilterGroupDTO finalGroup = elasticDTO.getFilters().get(0);
		assertNotNull(finalGroup.getGroups());
		assertTrue(finalGroup.getGroups().size() >= 1);
	}

	@Test
	void testExtractUserResponse_usingReflection_success() throws Exception {

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getIndex()).thenReturn("dw_logs");
		when(hit1.getSourceAsMap())
				.thenReturn(Map.of("logid", "LOG-1", "timestamp", "2025-01-01T10:00:00Z", "message", "warehouse msg"));

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getIndex()).thenReturn("dl_logs");
		when(hit2.getSourceAsMap())
				.thenReturn(Map.of("logid", "LOG-2", "timestamp", "2025-01-01T11:00:00Z", "message", "lake msg"));

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

		SearchResponse response = mock(SearchResponse.class);
		when(response.getHits()).thenReturn(hits);

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("extractUserResponse", SearchResponse.class);
		method.setAccessible(true);

		Map<String, List<Map<String, Object>>> result = (Map<String, List<Map<String, Object>>>) method
				.invoke(workStationServiceImpl, response);

		assertTrue(result.containsKey("dataWarehouse"));
		assertTrue(result.containsKey("dataLake"));

		assertEquals(1, result.get("dataWarehouse").size());
		assertEquals(1, result.get("dataLake").size());
	}

	@Test
	void testGetAllIndexNames_usingReflection_success() throws Exception {

		Set<String> indexSet = Set.of("INDEX_ONE", "INDEX_TWO");

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("getAllIndexNames", Set.class);
		method.setAccessible(true);

		String result = (String) method.invoke(workStationServiceImpl, indexSet);

		assertNotNull(result);
		assertTrue(result.contains("index_one"));
		assertTrue(result.contains("index_two"));
		assertTrue(result.contains(","));
	}

	@Test
	void testBuildFilterGroup_OnlyLogical() throws Exception {

		WorkStationSearchQueryDTO dto = new WorkStationSearchQueryDTO();
		dto.setFilters(List.of());
		dto.setGroups(List.of(new WorkStationSearchQueryDTO()));
		Method method = WorkStationServiceImpl.class.getDeclaredMethod("buildFilterGroup",
				WorkStationSearchQueryDTO.class);

		method.setAccessible(true);

		WorkStationSearchQueryEntity.ElasticSearchFilterGroup result = (WorkStationSearchQueryEntity.ElasticSearchFilterGroup) method
				.invoke(workStationServiceImpl, dto);

		assertNotNull(result);

	}

	@Test
	void testExecuteSearch_PrivateMethod_Success() throws Exception {

		SearchRequest searchRequest = new SearchRequest();

		MultiBucketsAggregation.Bucket bucket = mock(MultiBucketsAggregation.Bucket.class);
		when(bucket.getKeyAsString()).thenReturn("2024-01-01T10:00:00Z");
		when(bucket.getDocCount()).thenReturn(5L);

		List<MultiBucketsAggregation.Bucket> buckets = List.of(bucket);

		ParsedDateHistogram histogram = mock(ParsedDateHistogram.class);
		when(histogram.getBuckets()).thenReturn((List) buckets);

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("by_interval")).thenReturn(histogram);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Method method = WorkStationServiceImpl.class.getDeclaredMethod("executeSearch", SearchRequest.class);
		method.setAccessible(true);

		List<GraphDetailsDTO> result = (List<GraphDetailsDTO>) method.invoke(workStationServiceImpl, searchRequest);

		assertNotNull(result);
		assertEquals(1, result.size());

		GraphDetailsDTO dto = result.get(0);
		assertEquals(5L, dto.getCount());
		assertEquals("2024-01-01T10:00:00Z", dto.getOriginalTimeFormat());
		assertTrue(dto.getTimestamp() > 0);
	}

}
