package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.workstation.controller.WorkStationController;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.model.GraphsSpecificDTO;
import com.in2it.cats.workstation.model.HeaderDTO;
import com.in2it.cats.workstation.model.HeaderSuggestionDTO;
import com.in2it.cats.workstation.model.LogIdDropDownDTO;
import com.in2it.cats.workstation.model.LogIdInfoDTO;
import com.in2it.cats.workstation.model.LogsGraphRequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.model.WorkStationSearchQueryDTO;
import com.in2it.cats.workstation.service.WorkStationInsightsService;
import com.in2it.cats.workstation.service.WorkStationService;
import com.in2it.cats.workstation.model.CountAndVolumeDTO;
import com.in2it.cats.workstation.model.DataLakeDTO;
import com.in2it.cats.workstation.model.DataSuggetionDTO;
import com.in2it.cats.workstation.model.DataWareHouseDTO;
import com.in2it.cats.workstation.model.DocCountOnConnectionDTO;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.GraphDetailsDTO;

@ExtendWith(MockitoExtension.class)
public class WorkStationControllerTest {
	@InjectMocks
	private WorkStationController workStationController;
	@Mock
	private WorkStationService workStationService;
	@Mock
	private WorkStationInsightsService insightsService;

	@Test
	void testSaveSearchQuery() {
		when(workStationService.saveSearchQuery(new WorkStationSearchQueryDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.saveSearchQuery(new WorkStationSearchQueryDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).saveSearchQuery(new WorkStationSearchQueryDTO());
	}

	@Test
	void testGetDataForGraphRepresentation() throws Exception {
		when(workStationService.getDataBySourceIdForGraphicalRepresentation(new GraphsSpecificDTO(), 2))
				.thenReturn(List.of());
		ResponseEntity<ResponseDTO> response = workStationController
				.getDataForGraphRepresentation(new GraphsSpecificDTO(), 2);
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataBySourceIdForGraphicalRepresentation(new GraphsSpecificDTO(), 2);
	}

	@Test
	void testGetIndexNameDeopDownOfDataWarehouse() {
		when(workStationService.getDataWarehouseIndex(new DataWareHouseDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController
				.getIndexNameDeopDownOfDataWarehouse(new DataWareHouseDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataWarehouseIndex(new DataWareHouseDTO());
	}

	@Test
	void testGetDataLakeIndexDropDown() {
		when(workStationService.getDataLakeIndexDropDown(new DataLakeDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<?> response = workStationController.getDataLakeIndexDropDown(new DataLakeDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataLakeIndexDropDown(new DataLakeDTO());
	}

	@Test
	void testGetAllWorkStation() {
		when(workStationService.getAllWorkStation(0, 10, "name")).thenReturn(Map.of());
		ResponseEntity<?> response = workStationController.getAllWorkStation(0, 10, "name");
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getAllWorkStation(0, 10, "name");
	}

	@Test
	void testDeleteWorkStation() {
		when(workStationService.deleteWorkStation("query")).thenReturn(anyString());
		ResponseEntity<?> response = workStationController.deleteWorkStation("query");
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).deleteWorkStation("query");
	}

	@Test
	void testSearch() {
		when(workStationService.search(new ElasticDTO())).thenReturn(Map.of());
		ResponseEntity<?> response = workStationController.search(new ElasticDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).search(new ElasticDTO());
	}

	@Test
	void testSearchV2() {
		when(workStationService.searchV2(new ElasticSearchV2DTO())).thenReturn(Map.of());
		ResponseEntity<?> response = workStationController.searchV2(new ElasticSearchV2DTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).searchV2(new ElasticSearchV2DTO());
	}

	@Test
	void testCompareJsonWithString() {
		when(workStationService.compareJsonWithString(anyMap(), anyString())).thenReturn(true);
		ResponseEntity<?> response = workStationController.compareJsonWithString(anyMap(), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).compareJsonWithString(anyMap(), anyString());
	}

	@Test
	void testGetDataLakeDropdown() {
		when(workStationService.getDataLakeDropdown()).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getDataLakeDropdown();
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataLakeDropdown();
	}

	@Test
	void testGetDatawarehouseDropdown() {
		when(workStationService.getDataWareHouseMasterDropdown()).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getDatawarehouseDropdown();
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataWareHouseMasterDropdown();
	}

	@Test
	void testCheckUniqueName() {
		when(workStationService.getUniqueName(anyString())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.checkUniqueName(anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getUniqueName(anyString());
	}

	@Test
	void testGetLogId() {
		when(workStationService.getAllLogId(new LogIdDropDownDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getLogId(new LogIdDropDownDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getAllLogId(new LogIdDropDownDTO());
	}
 
	@Test
	void testViewLogDetail() {
		when(workStationService.getLogData(anyString(), anyString())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.viewLogDetail(anyString(), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getLogData(anyString(), anyString());
	}

	@Test
	void testGetHeaderSuggestion() {
		when(workStationService.getHeaderSuggestion(new HeaderSuggestionDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getHeaderSuggestion(new HeaderSuggestionDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getHeaderSuggestion(new HeaderSuggestionDTO());
	}

	@Test
	void testGetDataSuggestion() {
		when(workStationService.getDataSuggestion(new DataSuggetionDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getDataSuggestion(new DataSuggetionDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getDataSuggestion(new DataSuggetionDTO());
	}

	@Test
	void testGetcountAndVolume() {
		when(workStationService.getCountAndVolume(new CountAndVolumeDTO())).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = workStationController.getcountAndVolume(new CountAndVolumeDTO());
		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(workStationService).getCountAndVolume(new CountAndVolumeDTO());
	}

	@Test
	void testGetAllLogsData() {

		LogIdInfoDTO dto = new LogIdInfoDTO();
		dto.setLogIds(List.of("log1", "log2"));

		ResponseDTO mockResponse = new ResponseDTO(true, "SUCCESS", null);

		when(workStationService.getAllLogsData(any(), eq(0), eq(10), any(), any(), any())).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = workStationController.getAllLogsData(dto, 0, 10);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());

		verify(workStationService).getAllLogsData(any(), eq(0), eq(10), any(), any(), any());
	}

	@Test
	void testGetDataOnConnection() throws IOException {

		DocCountOnConnectionDTO dto = new DocCountOnConnectionDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, "DATA", null);

		when(insightsService.getDataOnConnection(any())).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = workStationController.getDataOnConnection(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());

		verify(insightsService).getDataOnConnection(any());
	}

	@Test
	void testGetCurrentAndHistoricalLogs() {

		LogsGraphRequestDTO request = new LogsGraphRequestDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, "GRAPH", null);

		when(insightsService.getCurrentAndHistoricalLogs(any())).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = workStationController.getCurrentAndHistoricalLogs(request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());

		verify(insightsService).getCurrentAndHistoricalLogs(any());
	}

	@Test
	void testGetHeaderByModuleNameAndTableName() {

		HeaderDTO header = new HeaderDTO();
		header.setModuleName("ITSM");

		when(workStationService.getHeaderByModuleNameAndTableName("ITSM", "ALERTS")).thenReturn(header);

		ResponseEntity<ResponseDTO> response = workStationController.getHeaderByModuleNameAndTableName("ITSM",
				"ALERTS");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());

		verify(workStationService).getHeaderByModuleNameAndTableName("ITSM", "ALERTS");
	}

	@Test
	void testGetLogsDataCountAndVolume() {

		LogIdInfoDTO dto = new LogIdInfoDTO();
		dto.setIndexName(List.of("logs-index"));

		ResponseDTO mockResponse = new ResponseDTO(true, "COUNT", null);

		when(workStationService.getLogsDataOfCountAndVolume(any(), any(), eq(0), eq(10), any(), any(), any()))
				.thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = workStationController.getLogsDataCountAndVolume(dto, 0, 10);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());

		verify(workStationService).getLogsDataOfCountAndVolume(any(), any(), eq(0), eq(10), any(), any(), any());
	}

	@Test
	void testSearchWithSearchAfterKey() {

		ElasticSearchDTO dto = new ElasticSearchDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, "RESULT", null);

		when(workStationService.searchWithSearchAfterKey(any(), eq("abc123"))).thenReturn(mockResponse);

		ResponseDTO response = workStationController.searchWithSearchAfterKey(dto, "abc123");

		assertTrue(response.isSuccess());

		verify(workStationService).searchWithSearchAfterKey(any(), eq("abc123"));
	}

	@Test
	void testSearchAllData() {

		ElasticSearchDTO dto = new ElasticSearchDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, "DATA", null);

		when(workStationService.searchAllData(any())).thenReturn(mockResponse);

		ResponseDTO response = workStationController.searchAllData(dto);

		assertTrue(response.isSuccess());

		verify(workStationService).searchAllData(any());
	}

	@Test
	void testIssueTesting() {

		String result = workStationController.issueTesting();

		assertEquals("System is up", result);
	}

}
