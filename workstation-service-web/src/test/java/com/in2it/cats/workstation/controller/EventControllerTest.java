package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.workstation.controller.EventController;
import com.in2it.cats.workstation.model.CustomViewDTO;
import com.in2it.cats.workstation.model.EventHeaderDataDTO;
import com.in2it.cats.workstation.model.PieChartSpecificDTO;
import com.in2it.cats.workstation.model.QueryDTO;
import com.in2it.cats.workstation.model.ResponseDTO; 
import com.in2it.cats.workstation.service.EventService;

@ExtendWith(MockitoExtension.class) 
public class EventControllerTest {  
	@InjectMocks
	private EventController eventController;
	@Mock
	private EventService eventService;

	@Test
	void testGetClassificationOverview() {
		when(eventService.getClassificationOverview("eventId", "schemaName")).thenReturn(new ResponseDTO());

		ResponseEntity<?> response = eventController.getClassificationOverview("eventId", "schemaName");

		assertEquals(HttpStatus.OK, response.getStatusCode());

		verify(eventService).getClassificationOverview("eventId", "schemaName");
	}
	@Test
	void testGetClassifiedAndUnClassifiedPer() {
	    PieChartSpecificDTO dto = new PieChartSpecificDTO();
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.classifiedAndUnClassifiedPercentage(dto))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getClassifiedAndUnClassifiedPer(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).classifiedAndUnClassifiedPercentage(dto);
	}
	
	@Test
	void testGetEventGraphResult() {
	    PieChartSpecificDTO dto = new PieChartSpecificDTO();
	    ResponseDTO mockResponse = new ResponseDTO();
	    Integer interval = 30;

	    when(eventService.eventGraphRepresentation(dto, interval))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getEventGraphResult(dto, interval);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).eventGraphRepresentation(dto, interval);
	}
	@Test
	void testEventToAlertFunnel() {
	    PieChartSpecificDTO dto = new PieChartSpecificDTO();
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.eventToAlertFunnel(dto))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.eventToAlertFunnel(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).eventToAlertFunnel(dto);
	}
	@Test
	void testSourceBreakDown() {
	    PieChartSpecificDTO dto = new PieChartSpecificDTO();
	    Map<String, Object> mockMap = new HashMap<>();

	    when(eventService.sourceBreakdown(dto)).thenReturn(mockMap);

	    ResponseEntity<?> response =
	            eventController.sourceBreakDown(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).sourceBreakdown(dto);
	}
	@Test
	void testEventVolumeTrends() { 
	    PieChartSpecificDTO dto = new PieChartSpecificDTO();
	    Integer interval = 30;
	    Map<String, Object> mockMap = new HashMap<>();

	    when(eventService.eventVolumeTrends(dto, interval))
	            .thenReturn(mockMap);

	    ResponseEntity<?> response =
	            eventController.eventVolumeTrends(dto, interval);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).eventVolumeTrends(dto, interval);
	}

	@Test
	void testSaveQuery() {
	    QueryDTO dto = new QueryDTO();
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.saveQuery(dto)).thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response = eventController.saveQuery(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).saveQuery(dto);
	}

	@Test
	void testIsUniqueQueryName() {
	    String queryName = "testQuery";
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.isUniqueQueryName(queryName)).thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.isUniqueQueryName(queryName);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).isUniqueQueryName(queryName);
	}
	
	@Test
	void testGetAllQuery() {
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getAllQuery()).thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getAllQuery();

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getAllQuery();
	}
	
	@Test
	void testGetGroupEventsOptimized() {
	    String eventId = "event123";
	    int page = 0;
	    int size = 10;
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getSimilarEvents(eventId, page, size))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getGroupEventsOptimized(eventId, page, size);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getSimilarEvents(eventId, page, size);
	}

	@Test
	void testSaveAndGetCustomView() {
	    CustomViewDTO dto = new CustomViewDTO();
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.saveAndUpdateCustomView(dto))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.saveAndGetCustomView(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).saveAndUpdateCustomView(dto);
	}

	@Test
	void testGetEventHeaderWithCount() {
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getEventHeaderWithCount())
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getEventHeaderWithCount();

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getEventHeaderWithCount();
	}
	
	@Test
	void testGetEventHeaderWithData() {
	    EventHeaderDataDTO dto = new EventHeaderDataDTO();
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getEventHeaderWithData(any(EventHeaderDataDTO.class)))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getEventHeaderWithData(dto);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getEventHeaderWithData(dto);
	}
	@Test
	void testGetCustomView() {
	    String id = "view123";
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getCustomView(id)).thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getCustomView(id);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getCustomView(id);
	}

	@Test
	void testValidateViewName() {
	    String viewName = "MyView";
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.validateViewName(viewName))
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.validateViewName(viewName);

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).validateViewName(viewName);
	}
	@Test
	void testGetCustomViewDropDown() {
	    ResponseDTO mockResponse = new ResponseDTO();

	    when(eventService.getCustomViewDropDown())
	            .thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response =
	            eventController.getCustomViewDropDown(); 

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    verify(eventService).getCustomViewDropDown();
	}


}
