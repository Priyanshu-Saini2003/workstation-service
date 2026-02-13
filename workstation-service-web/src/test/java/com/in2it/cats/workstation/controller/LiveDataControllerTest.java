package com.in2it.cats.workstation.controller;

import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.service.AlertService;
import com.in2it.cats.workstation.service.EventService;
import com.in2it.cats.workstation.service.SocketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Map;

@ExtendWith(MockitoExtension.class)
class LiveDataControllerTest {

	@Mock
	private AlertService alertService;

	@Mock
	private EventService eventService;

	@Mock
	private SocketService socketService;

	@InjectMocks
	private LiveDataController liveDataController;

	@Test
	void testGetLogsData() {

		ElasticDTO dto = new ElasticDTO();

		when(socketService.getLiveData(any(), eq("log-room"))).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getLogsData(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(socketService).getLiveData(dto, "log-room");
	}

	@Test
	void testGetPaginatedLogs() {

		ElasticDTO dto = new ElasticDTO();

		when(socketService.getPaginatedLogs(any())).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getPaginatedLogs(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(socketService).getPaginatedLogs(dto);
	}

	@Test
	void testGetEventData() {

		EventRequestDTO dto = new EventRequestDTO();

		when(eventService.getEventData(anyString(), any())).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getEventData(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(eventService).getEventData("event-room", dto);
	}

	@Test
	void testGetAlertData() {

		AlertRequestDTO dto = new AlertRequestDTO();

		when(alertService.getAlertData(anyString(), any())).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getAlertData(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertService).getAlertData("alert-room", dto);
	}

	@Test
	void testGetEventDataLog() {

		EventLogRequestDTO dto = new EventLogRequestDTO();

		when(eventService.getEventLog(any())).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getEventDataLog(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(eventService).getEventLog(dto);
	}

	@Test
	void testGetPaginatedAlert() {

		AlertRequestDTO dto = new AlertRequestDTO();

		when(alertService.getPaginatedAlert(any())).thenReturn(Map.of());

		ResponseEntity<?> response = liveDataController.getPaginatedAlert(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertService).getPaginatedAlert(dto);
	}
}
