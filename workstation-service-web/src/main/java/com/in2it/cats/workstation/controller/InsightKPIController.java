package com.in2it.cats.workstation.controller;

import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.service.InsightKPIService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/workstation/api/v3")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
public class InsightKPIController {

	@Autowired
	private InsightKPIService insightKPIService;

	@Operation(summary = "${events.real.time.line}")
	@GetMapping("/events-real-time-line")
	public ResponseDTO getRealTimeLine(@RequestParam long startDate, @RequestParam long endDate,
			@RequestParam long interval, @RequestParam List<String> schemaName) {
		return insightKPIService.getRealTimeLine(startDate, endDate, interval, schemaName);
	}
	
	
	@Operation(summary = "${events.device.count.bar}")
	@GetMapping("/events-device-count-bar")
	public ResponseDTO getDeviceCountBar(@RequestParam long startDate, @RequestParam long endDate,
			 @RequestParam List<String> schemaName) {
		return insightKPIService.getDeviceCountBar(startDate, endDate, schemaName);
	}
	
	@Operation(summary = "${events.top.ten.categories}")
	@GetMapping("/events-top-10-categories")
	public ResponseDTO getTopTenCategories(@RequestParam long startDate, @RequestParam long endDate,
			 @RequestParam List<String> schemaName) {
		return insightKPIService.getTopTenCategories(startDate, endDate, schemaName);
	}
}
