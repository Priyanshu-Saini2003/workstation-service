package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.workstation.controller.AlertController;
import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.service.AlertKpiService;
import com.in2it.cats.workstation.service.AlertService;
import com.in2it.cats.workstation.service.EventService;

@ExtendWith(MockitoExtension.class)
class AlertControllerTest {

	@Mock
	private AlertService alertService;

	@Mock
	private EventService eventService;

	@Mock
	private AlertKpiService alertKpiService;

	@InjectMocks
	private AlertController alertController;

	private ResponseDTO successResponse() {
		return new ResponseDTO(true, new HashMap<>(), null);
	}

	@Test
	void testGetAllResolutionCategory() {
		when(alertService.getAllResolutionCategory()).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getAllResolutionCategory();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getAllResolutionCategory();
	}

	@Test
	void testGetAlertDetails() {
		when(alertService.getAlertDetails(anyString())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getAlertDetails("A1");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getAlertDetails("A1");
	}

	@Test
	void testGetAlertStatus() {
		when(alertService.getAlertStatus()).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getAlertStatus();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getAlertStatus();
	}

	@Test
	void testUpdateAlertStatus() {
		when(alertService.updateAlertStatus(anyString(), anyString())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.updateAlertStatus("A1", "CLOSED");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).updateAlertStatus("A1", "CLOSED");
	}

	@Test
	void testResolveCategoryStatus() {
		ResolveCategoryDTO dto = new ResolveCategoryDTO();
		when(alertService.resolveCategoryStatus(any())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.resolveCategoryStatus(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).resolveCategoryStatus(dto);
	}

	@Test
	void testGetWorkflowLogEntry() {
		when(alertService.getWorkflowLogEntry(anyString(), anyString())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getTicketLog("1", "T1");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getWorkflowLogEntry("1", "T1");
	}

	@Test
	void testCreateWorkLog() {
		WorkLogDTO dto = new WorkLogDTO();
		when(alertService.createWorkLog(any())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.createWorkLog(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).createWorkLog(dto);
	}

	@Test
	void testApplyTagsOnAlert() {
		AddAlertTagDTO dto = new AddAlertTagDTO();
		when(alertService.applyTagsOnAlert(any())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.applyTagsOnAlert(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).applyTagsOnAlert(dto);
	}

	@Test
	void testGetAlertTags() {
		when(alertService.getAlertTags()).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getAlertTags();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getAlertTags();
	}

	@Test
	void testGetOperationalEfficiencyKpis() {
		Map<String, Object> map = new HashMap<>();
		when(alertKpiService.getOperationalEfficiencyKpis(anyLong(), anyLong())).thenReturn(map);

		Map<String, Object> response = alertController.getOperationalEfficiencyKpis(1L, 2L);

		assertNotNull(response);
		verify(alertKpiService).getOperationalEfficiencyKpis(1L, 2L);
	}

	@Test
	void testGetQualityAccuracyKpis() {
		Map<String, Object> map = new HashMap<>();
		when(alertKpiService.getAlertQualityAndAccuracyKpis(anyLong(), anyLong())).thenReturn(map);

		Map<String, Object> response = alertController.getQualityAccuracyKpis(1L, 2L);

		assertNotNull(response);
		verify(alertKpiService).getAlertQualityAndAccuracyKpis(1L, 2L);
	}

	@Test
	void testGetRunbookDetails() {
		when(alertService.getRunbookDetails(anyInt(), anyInt(), anyString())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getRunbookDetails(0, 10, "A1");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getRunbookDetails(0, 10, "A1");
	}

	@Test
	void testGetRunbookInstanceDetails() {
		when(alertService.getInstanceDetails(anyString())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.getInstanceDetails("RB1");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getInstanceDetails("RB1");
	}

	@Test
	void testSaveRunbookInstanceDetails() {
		Map<String, Object> payload = new HashMap<>();
		when(alertService.saveInstanceDetails(any())).thenReturn(successResponse());

		ResponseEntity<ResponseDTO> response = alertController.saveRunbookDetails(payload);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).saveInstanceDetails(payload);
	}

	@Test
	void testGetAlertHeaderWithCount() {
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(alertService.getAlertHeaderWithCount()).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = alertController.getAlertHeaderWithCount();

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(alertService).getAlertHeaderWithCount();
	}

	@Test
	void testGetAlertHeaderWithData() {
		EventHeaderDataDTO dto = new EventHeaderDataDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);

		when(eventService.getEventHeaderWithData(any())).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = alertController.getAlertHeaderWithData(dto);

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		verify(eventService).getEventHeaderWithData(any());
	}

	@Test
	void testGetWidgetData() {
		when(alertService.getWidgetData(anyString(), anyString())).thenReturn(new ResponseDTO());

		ResponseEntity<?> response = alertController.getWidgetData("ALERT", "COUNT");

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertService).getWidgetData("ALERT", "COUNT");
	}

	@Test
	void testIsUniqueData() {
		when(alertService.isUniqueData(anyString())).thenReturn(new ResponseDTO());

		ResponseEntity<?> response = alertController.isUniqueData("TestName");

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertService).isUniqueData("TestName");
	}

	@Test
	void testGetViewDropDownViewDetails() {
		when(alertService.getViewDropDownViewDetails(anyString())).thenReturn(new ResponseDTO());

		ResponseEntity<?> response = alertController.getViewDropDownViewDetails("VIEW1");

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertService).getViewDropDownViewDetails("VIEW1");
	}

	@Test
	void testSaveAndUpdateAlertView() {
		AlertCustomViewDTO dto = new AlertCustomViewDTO();
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);

		when(alertService.saveAndUpdateAlertView(dto)).thenReturn(mockResponse);

		ResponseEntity<ResponseDTO> response = alertController.saveAndUpdateAlertView(dto);

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());

		verify(alertService).saveAndUpdateAlertView(dto);
	}

	@Test
	void testGetViewDropDown() {
		Map<String, Object> dropdownData = new HashMap<>();
		dropdownData.put("views", List.of("View1", "View2"));

		when(alertService.getViewDropDown()).thenReturn(new ResponseDTO(true, dropdownData, null));

		ResponseEntity<?> response = alertController.getViewDropDown();

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());

		verify(alertService).getViewDropDown();
	}

	@Test
	void testGetAlertWorklogDetails() {
		when(alertService.getAlertWorklogDetails("ticket-id")).thenReturn(new ResponseDTO());

		ResponseEntity<ResponseDTO> response = alertController.getAlertWorklogDetails("ticket-id");

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());

		verify(alertService).getAlertWorklogDetails("ticket-id");
	}
}
