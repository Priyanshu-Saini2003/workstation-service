package com.in2it.cats.workstation.controller;

import java.util.Arrays;
import java.util.Map;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.workstation.service.EventService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RequestMapping("/workstation/event")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
public class EventController {


	@Autowired
	private EventService eventService;

	
	@Operation(description="event.overview")
	@GetMapping("event-overview")
	public ResponseEntity<?> getClassificationOverview(@RequestParam String eventId, @RequestParam String schemaName){
		return ResponseEntity.ok(eventService.getClassificationOverview(eventId, schemaName));
		
	}


    @Operation(summary = "${classified.unclassified.per}")
    @PostMapping("/classified-and-unclassified-percentage")
    public ResponseEntity<ResponseDTO> getClassifiedAndUnClassifiedPer(@RequestBody PieChartSpecificDTO pieChartSpecificDTO) {
        ResponseDTO responseDTO = eventService.classifiedAndUnClassifiedPercentage(pieChartSpecificDTO);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @Operation(summary = "${event.graph}")
    @PostMapping("/event-graph-representation")
    public ResponseEntity<ResponseDTO> getEventGraphResult(@RequestBody PieChartSpecificDTO pieChartSpecificDTO,@RequestParam(required = false, defaultValue = "30") Integer interval) {
        ResponseDTO responseDTO = eventService.eventGraphRepresentation(pieChartSpecificDTO, interval);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @Operation(summary = "${event.to.alert.funnel}")
    @PostMapping("/event-to-alert-funnel")
    public ResponseEntity<ResponseDTO> eventToAlertFunnel(@RequestBody PieChartSpecificDTO pieChartSpecificDTO) {
        ResponseDTO responseDTO = eventService.eventToAlertFunnel(pieChartSpecificDTO);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @Operation(summary = "${source.breakdown}")
    @PostMapping("/source-breakdown")
    public ResponseEntity<?> sourceBreakDown(@RequestBody PieChartSpecificDTO pieChartSpecificDTO) {
        Map<String,Object> responseDTO = eventService.sourceBreakdown(pieChartSpecificDTO);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @Operation(summary = "${event.volume.trends}")
    @PostMapping("/event-volume-trends")
    public ResponseEntity<?> eventVolumeTrends(@RequestBody PieChartSpecificDTO pieChartSpecificDTO,@RequestParam(required = false, defaultValue = "30") Integer interval) {
        Map<String,Object> responseDTO = eventService.eventVolumeTrends(pieChartSpecificDTO,interval);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }
    
    @Operation(summary = "${save.event.query}")
    @PostMapping("/save/event-query")
    public ResponseEntity<ResponseDTO> saveQuery(@RequestBody QueryDTO queryDTO) {
        ResponseDTO response = eventService.saveQuery(queryDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${check.unique.name}")
    @GetMapping("/check-unique-event-query-name")
    public ResponseEntity<ResponseDTO> isUniqueQueryName(@RequestParam String queryName) {
        ResponseDTO response = eventService.isUniqueQueryName(queryName);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${all.event.query}")
    @GetMapping("/all-event-query")
    public ResponseEntity<ResponseDTO> getAllQuery() {
        ResponseDTO response = eventService.getAllQuery();
        return ResponseEntity.ok(response);
    }
    @Operation(summary = "${similar.events}")
    @GetMapping("/similar-events")
    public ResponseEntity<ResponseDTO> getGroupEventsOptimized(
            @RequestParam("event_id") String eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
    	ResponseDTO response = eventService.getSimilarEvents(eventId, page, size);
        return ResponseEntity.ok(response);
    }


    @Operation(summary = "${save.custom.view}")
    @PostMapping("/save-and-update-custom-view")
    public ResponseEntity<ResponseDTO> saveAndGetCustomView(@RequestBody CustomViewDTO customViewDTO) {
        ResponseDTO response = eventService.saveAndUpdateCustomView(customViewDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${header.filter.count}")
    @GetMapping("/header-filter-count")
    public ResponseEntity<ResponseDTO> getEventHeaderWithCount( ) {   
    	ResponseDTO response = eventService.getEventHeaderWithCount();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${header.filter.data}")
    @PostMapping("/header-filter-data")
    public ResponseEntity<ResponseDTO> getEventHeaderWithData(@RequestBody EventHeaderDataDTO eventHeaderDataDTO ) { 
    	eventHeaderDataDTO.setSchemaName(Arrays.asList(Constants.SOCKET_EVENT_INDEX));
    	ResponseDTO response = eventService.getEventHeaderWithData(eventHeaderDataDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${get.custom.view}")
    @GetMapping("/get-custom-view")
    public ResponseEntity<ResponseDTO> getCustomView(@RequestParam String id) {
        ResponseDTO response = eventService.getCustomView(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${dropdown.of.custom.view}")
    @GetMapping("/dropdown-of-custom-view")
    public ResponseEntity<ResponseDTO> getCustomViewDropDown() {
        ResponseDTO response = eventService.getCustomViewDropDown();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${validate.custom.view.name}")
    @GetMapping("/validate-custom-view-name")
    public ResponseEntity<ResponseDTO> validateViewName(@RequestParam String viewName) {
        ResponseDTO response = eventService.validateViewName(viewName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/event-group-details")
    public ResponseEntity<ResponseDTO> getEventGroupDetails(@RequestParam("event_id") String eventId)
    {
        ResponseDTO response = eventService.getEventGroupDetails(eventId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary="${iserve.ci.details}")
    @GetMapping("/iserve-ci-details")
    public ResponseEntity<?> getIServeCiDetails(@RequestParam String eventId, @RequestParam String schemaName){
        return ResponseEntity.ok(eventService.getIServeCiDetails(eventId, schemaName));

    }

    @PostMapping("/log-ingestionVolume")
    public ResponseEntity getLogIngestionVolume(@RequestBody LogDashboardRequestDTO logDashboardRequestDTO, @RequestParam  Integer interval) {
        Map<String, Object> responseDTO = eventService.getLogIngestionVolumes(logDashboardRequestDTO, interval);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @PostMapping("/active-log-percentage")
    public ResponseEntity getActiveLogPercentage(@RequestBody LogDashboardRequestDTO logDashboardRequestDTO, @RequestParam  Integer interval) {
        Map<String, Object> responseDTO = eventService.getActiveLogPercentage(logDashboardRequestDTO, interval);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }
}
