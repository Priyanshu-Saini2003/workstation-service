package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.workstation.controller.SeverityGraphController;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.SeverityGraphService;

@ExtendWith(MockitoExtension.class)
public class SeverityGraphControllerTest {
	@InjectMocks
	private SeverityGraphController severityGraphController;
	@Mock
	private SeverityGraphService severityGraphService;

	@Test
	void testGetAllSeverityCount() {
		
		when(severityGraphService.getAllSeverityCount(List.of("index1"))).thenReturn(new ResponseDTO());
		ResponseEntity<ResponseDTO> response = severityGraphController.getAllSeverityCount(List.of("index1"));
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNull(response.getBody().getErrorInfo());

		verify(severityGraphService).getAllSeverityCount(List.of("index1"));
	}
}
 