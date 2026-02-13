package com.in2it.cats.workstation.controller;


import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.service.AlertKpiService;
import com.in2it.cats.workstation.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.model.AddAlertTagDTO;
import com.in2it.cats.workstation.model.AlertCustomViewDTO;
import com.in2it.cats.workstation.model.AlertVolumeGraphReqDTO;
import com.in2it.cats.workstation.model.EventHeaderDataDTO;
import com.in2it.cats.workstation.model.ResolveCategoryDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.model.WorkLogDTO;
import com.in2it.cats.workstation.service.AlertService;
import com.in2it.cats.workstation.service.EventService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RequestMapping("/workstation/alert")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
public class AlertController {

    @Autowired
    AlertService alertService;
    @Autowired
	private EventService eventService;

    @Autowired
    AlertKpiService alertKpiService;

    @Operation(summary = "${resolution.category}")
    @GetMapping("/resolution-category")
    public ResponseEntity<ResponseDTO> getAllResolutionCategory(){
        return ResponseEntity.ok(alertService.getAllResolutionCategory());
    }
    @Operation(summary = "${alert.details}")
    @GetMapping("/alert-details")
    public ResponseEntity<ResponseDTO> getAlertDetails(String alertId){
        return ResponseEntity.ok(alertService.getAlertDetails(alertId));
    }


    @Operation(summary = "${alert.status}")
    @GetMapping("/alert-status")
    public ResponseEntity<ResponseDTO> getAlertStatus(){
        return ResponseEntity.ok(alertService.getAlertStatus());
    }

    @Operation(summary = "${update.status}")
    @GetMapping("/update-status")
    public ResponseEntity<ResponseDTO> updateAlertStatus(@RequestParam String alertId, @RequestParam String status){
        return ResponseEntity.ok(alertService.updateAlertStatus(alertId,status));
    }

    @Operation(summary = "${resolve.category.status}")
    @PostMapping("/resolve-category-status")
    public ResponseEntity<ResponseDTO> resolveCategoryStatus(@RequestBody ResolveCategoryDTO resolveCategoryDTO){
        return ResponseEntity.ok(alertService.resolveCategoryStatus(resolveCategoryDTO));
    }

    @Operation(summary = "${get.workflowLogEntry}")
    @GetMapping("/all-worklogEntry")
    public ResponseEntity<ResponseDTO> getTicketLog(@RequestParam("id") String id,@RequestParam("ticketId") String ticketId){
        return ResponseEntity.ok(alertService.getWorkflowLogEntry(id,ticketId));
    }

    @Operation(summary = "${create.worklogEntry}")
    @PostMapping("/create-worklogEntry")
    public ResponseEntity<ResponseDTO> createWorkLog(@RequestBody WorkLogDTO ticketLogDTO){
        return ResponseEntity.ok(alertService.createWorkLog(ticketLogDTO));
    }

    @Operation(summary = "${alert.header.filter.count}")
    @GetMapping("/alert-header-filter-count")
    public ResponseEntity<ResponseDTO> getAlertHeaderWithCount() {
    	ResponseDTO response = alertService.getAlertHeaderWithCount();
        return ResponseEntity.ok(response);
    }


    @Operation(summary = "${apply.tags.on.alert}")
    @PostMapping("/apply-tags-on-alert")
    public ResponseEntity<ResponseDTO> applyTagsOnAlert(@RequestBody AddAlertTagDTO addAlertTagDTO){
        return ResponseEntity.ok(alertService.applyTagsOnAlert(addAlertTagDTO));
    }
    @Operation(summary = "${get.alert.tags}")
    @GetMapping("/get-alert-tags")
    public ResponseEntity<ResponseDTO> getAlertTags(){
        return ResponseEntity.ok(alertService.getAlertTags());
    }

    @GetMapping("/operational-kpi")
    public Map<String, Object> getOperationalEfficiencyKpis(@RequestParam long startTime, @RequestParam long endTime){
       return alertKpiService.getOperationalEfficiencyKpis(startTime,endTime);
    }

    @Operation(summary = "${alert.header.filter.data}")
    @PostMapping("/altert-header-filter-data")
    public ResponseEntity<ResponseDTO> getAlertHeaderWithData(@RequestBody EventHeaderDataDTO eventHeaderDataDTO ) {
    	eventHeaderDataDTO.setSchemaName(Arrays.asList(Constants.SOCKET_ALERT_INDEX));
    	ResponseDTO response = eventService.getEventHeaderWithData(eventHeaderDataDTO);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "${save.update.alert.view}")
    @PostMapping("/save-and-update-alert-view")
    public ResponseEntity<ResponseDTO> saveAndUpdateAlertView(@RequestBody AlertCustomViewDTO alertViewDTO) {
        ResponseDTO response = alertService.saveAndUpdateAlertView(alertViewDTO);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary ="${dropdown.view}")
    @GetMapping("/dropdown-view")
    public ResponseEntity<?> getViewDropDown(){
        return ResponseEntity.ok( alertService.getViewDropDown());
    }
    
    @Operation(summary ="${dropdown.view.details}")
    @GetMapping("/dropdown-view-details")
    public ResponseEntity<?> getViewDropDownViewDetails(@RequestParam String id){
        return ResponseEntity.ok( alertService.getViewDropDownViewDetails(id));
    }
    
    @Hidden
    @Operation(summary ="${exits.by.name}")
    @GetMapping("/exits-by-name")
    public ResponseEntity<?> isUniqueData(@RequestParam String name){
        return ResponseEntity.ok( alertService.isUniqueData(name));
    }

    @GetMapping("/quality-accuracy-kpi")
    public Map<String, Object> getQualityAccuracyKpis(@RequestParam long startTime, @RequestParam long endTime){
        return alertKpiService.getAlertQualityAndAccuracyKpis(startTime,endTime);
    }

    @Operation(summary ="${widget.data}")
    @GetMapping("/widget-data")
    public ResponseEntity<?> getWidgetData(@RequestParam String moduleName, @RequestParam String kpiName){
        return ResponseEntity.ok( alertService.getWidgetData(moduleName,kpiName));
    }
    
    @Operation(summary = "${runbook.instance.details}")
    @GetMapping("/runbook-instance-details")
    public ResponseEntity<ResponseDTO> getInstanceDetails(@RequestParam String runbookId) {
        return ResponseEntity.ok( alertService.getInstanceDetails(runbookId));
    }
    
    @Operation(summary = "${runbook.details}")
    @GetMapping("/runbook-details")
    public ResponseEntity<ResponseDTO> getRunbookDetails(@RequestParam int page,@RequestParam(defaultValue ="10") int size,@RequestParam String alertId) {
        return ResponseEntity.ok( alertService.getRunbookDetails(page,size,alertId));
    }
    
    @Operation(summary ="${save.instance.details}")
    @PostMapping("/save-instance-details")
    public ResponseEntity<ResponseDTO> saveRunbookDetails(@RequestBody Map<String, Object> runbookDetails) {
    	
        return ResponseEntity.ok(alertService.saveInstanceDetails(runbookDetails));
    }

    @Operation(summary = "${alert.worklog.details}")
    @GetMapping("/alert-worklog-details")
    public ResponseEntity<ResponseDTO> getAlertWorklogDetails(String ticketId){
        return ResponseEntity.ok(alertService.getAlertWorklogDetails(ticketId));
    }

//    @Operation(summary = "${alert.public.private.worklog}")
//    @GetMapping("/alert-public-private-worklog")
//    public ResponseEntity<ResponseDTO> getPublicAndPrivateWorklog(String ticketId){
//        return ResponseEntity.ok(alertService.getPublicAndPrivateWorklog(ticketId));
//    }

    @Operation(summary = "${alert.count}")
    @GetMapping("/alert-count")
    public ResponseEntity<ResponseDTO> getAlertCount(){
        return ResponseEntity.ok(alertService.getAlertCount());
    }

    @Operation(summary = "${alert.list}")
    @GetMapping("/alert-list")
    public ResponseEntity<ResponseDTO> getAlertList(){
        return ResponseEntity.ok(alertService.getAlertList());
    }

    @Operation(summary = "${alert.list}")
    @GetMapping("/v2/alert-list")
    public ResponseEntity<ResponseDTO> getAlertList(@RequestParam(required = false) String searchAfterKey){
        return ResponseEntity.ok(alertService.getAlertList(searchAfterKey));
    }
}
