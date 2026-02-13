package com.in2it.cats.workstation.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.SeverityGraphService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RequestMapping("/workstation")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
public class SeverityGraphController {
	
	@Autowired
	SeverityGraphService severityGraphService;
	
	
		/*
		 * This method take DTO which contains list of index name 
		 * @return value
		 * @return percentage of value
		 * @return total count of value
		 */
	    @Operation(summary = "${severity.percentage.count}")
	    @PostMapping("/severity-count")
	    public ResponseEntity<ResponseDTO> getAllSeverityCount(@RequestBody List<String> indexIds) {
	        ResponseDTO responseDTO = severityGraphService.getAllSeverityCount(indexIds);
	        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

	    }
	
}
