package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.SystemOverviewService;

@ExtendWith(MockitoExtension.class)
public class SystemOverviewControllerTest {
	@InjectMocks
	private SystemOverviewController systemOverviewController;

	@Mock
	private SystemOverviewService systemOverviewService;

	@Test
	void testGetTotalAlarms() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getTotalAlarm(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseDTO response = systemOverviewController.getTotalAlarms(anyLong(), anyLong());
		assertTrue(response.isSuccess());
		verify(systemOverviewService).getTotalAlarm(anyLong(), anyLong());
	}

	@Test
	void testGetTotalAction() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getTotalAction(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseDTO response = systemOverviewController.getTotalAction(anyLong(), anyLong());
		assertTrue(response.isSuccess());
		verify(systemOverviewService).getTotalAction(anyLong(), anyLong());
	}

	@Test
	void testGetNoiseReduction() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getNoiseReduction(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseDTO response = systemOverviewController.getNoiseReduction(anyLong(), anyLong());
		assertTrue(response.isSuccess());
		verify(systemOverviewService).getNoiseReduction(anyLong(), anyLong());
	}

	@Test
	void testGetTotalIncidents() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getTotalIncident(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseDTO response = systemOverviewController.getTotalIncidents(anyLong(), anyLong());
		assertTrue(response.isSuccess());
		verify(systemOverviewService).getTotalIncident(anyLong(), anyLong());
	}

	@Test
	void testGetOpenIncidents() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getOpenIncident(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseDTO response = systemOverviewController.getOpenIncidents(anyLong(), anyLong());
		assertTrue(response.isSuccess());
		verify(systemOverviewService).getOpenIncident(anyLong(), anyLong());
	}

	@Test
	void testGetTotalLogsDetails() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getTotalLogsDetails(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = systemOverviewController.getTotalLogsDetails(anyLong(), anyLong());
		assertTrue(response.getBody().isSuccess());
		verify(systemOverviewService).getTotalLogsDetails(anyLong(), anyLong());
	} 

	@Test
	void testGetTotalEventsDetails() {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(systemOverviewService.getTotalEventsDetails(anyLong(), anyLong())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = systemOverviewController.getTotalEventsDetails(anyLong(), anyLong());
		assertTrue(response.getBody().isSuccess());
		verify(systemOverviewService).getTotalEventsDetails(anyLong(), anyLong());
	}

}
