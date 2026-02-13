package com.in2it.cats.workstation.controller;


import com.in2it.cats.workstation.model.OverviewRequestDTO;

import com.in2it.cats.workstation.model.RequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;

import com.in2it.cats.workstation.service.SystemOverviewService;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;


@RequestMapping("/workstation/overview")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
@Tag(name = "System Overview Dashboard")
@RequiredArgsConstructor
public class SystemOverviewController {

    private final SystemOverviewService systemOverviewService;

    @Operation(summary = "${technology.overview}")
    @PostMapping("/technology-overview")
    public ResponseEntity<?> getTechnologyOverview(@RequestBody OverviewRequestDTO overviewRequestDTO){

        return  ResponseEntity.ok(systemOverviewService.getTechnologyOverview(overviewRequestDTO));
    }

    @GetMapping("/get-total-action/{startTime}/{endTime}")
    public ResponseDTO getTotalAction(@PathVariable long startTime,@PathVariable  long endTime){
       return systemOverviewService.getTotalAction(startTime, endTime);
    }

    @GetMapping("/get-noise-reduction/{startTime}/{endTime}")
    public ResponseDTO getNoiseReduction(@PathVariable long startTime, @PathVariable  long endTime){
       return systemOverviewService.getNoiseReduction(startTime, endTime);
    }

	@Operation(summary = "${get.total.alarm}")
	@GetMapping("/total-alarm/{startTime}/{endTime}")
	ResponseDTO getTotalAlarms(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
		return systemOverviewService.getTotalAlarm(startTime, endTime);
	}
	
	@Operation(summary = "${get.total.incident}")
	@GetMapping("/total-incident/{startTime}/{endTime}")
	ResponseDTO getTotalIncidents(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
		return systemOverviewService.getTotalIncident(startTime, endTime);
	}
	
	@Operation(summary = "${get.open.incident}")
	@GetMapping("/open-incident/{startTime}/{endTime}")
	ResponseDTO getOpenIncidents(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
		return systemOverviewService.getOpenIncident(startTime, endTime);
	}


    @Operation(summary = "${get.total.logs}")
    @GetMapping("/total-logs/{startTime}/{endTime}")
    public ResponseEntity<ResponseDTO> getTotalLogsDetails(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
        ResponseDTO responseDTO = systemOverviewService.getTotalLogsDetails(startTime,endTime);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @Operation(summary = "${get.total.events}")
    @GetMapping("/total-events/{startTime}/{endTime}")
    public ResponseEntity<ResponseDTO> getTotalEventsDetails(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
        ResponseDTO responseDTO = systemOverviewService.getTotalEventsDetails(startTime,endTime);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @Operation(summary = "${get.domain}")
    @GetMapping("/get-domain/{startTime}/{endTime}")
    public ResponseEntity<ResponseDTO> getDomain(@PathVariable("startTime") long startTime, @PathVariable("endTime") long endTime) {
        ResponseDTO responseDTO = systemOverviewService.getDomains(startTime,endTime);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @PostMapping("/connection-name-info")
    public ResponseEntity<?> groupByConnectionName(@RequestBody RequestDTO RequestDTO) throws IOException {

        return  ResponseEntity.ok(systemOverviewService.groupByConnectionName(RequestDTO));
    }

    @PostMapping("/log-schema-compliance")
    public ResponseEntity<?> logSchemaCompliance(@RequestBody RequestDTO RequestDTO) throws IOException {

        return  ResponseEntity.ok(systemOverviewService.logSchemaCompliance(RequestDTO));
    }

}
