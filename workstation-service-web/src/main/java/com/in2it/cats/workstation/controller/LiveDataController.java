package com.in2it.cats.workstation.controller;

import com.in2it.cats.workstation.model.*;
import com.in2it.cats.workstation.service.AlertService;
import com.in2it.cats.workstation.service.EventService;
import com.in2it.cats.workstation.service.SocketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/workstation")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
@RequiredArgsConstructor
public class LiveDataController {

    private final AlertService alertService;
    private final EventService eventService;
    private final SocketService socketService;

    @Operation(summary = "${workstation.log}")
    @PostMapping("/logs")
    public ResponseEntity<?> getLogsData(@RequestBody ElasticDTO elasticDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(socketService.getLiveData(elasticDTO,"log-room"));
    }

    @Operation(summary = "${workstation.log}")
    @PostMapping("/paginated-logs")
    public ResponseEntity<?> getPaginatedLogs(@RequestBody ElasticDTO elasticDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(socketService.getPaginatedLogs(elasticDTO));
    }

    @Operation(summary = "${workstation.event}")
    @PostMapping("/events")
    public ResponseEntity<?> getEventData(@RequestBody EventRequestDTO eventRequestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(eventService.getEventData("event-room", eventRequestDTO));
    }

    @Operation(summary = "${workstation.alert}")
    @PostMapping("/alerts")
    public ResponseEntity<?> getAlertData(@RequestBody AlertRequestDTO alertRequestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(alertService.getAlertData("alert-room", alertRequestDTO));
    }


    @Operation(summary = "${workstation.event.log}")
    @PostMapping("/events-log")
    public ResponseEntity<?> getEventDataLog(@RequestBody EventLogRequestDTO eventRequestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(eventService.getEventLog(eventRequestDTO));
    }
    @Operation(summary = "${workstation.alert}")
    @PostMapping("/paginated-alerts")
    public ResponseEntity<?> getPaginatedAlert(@RequestBody AlertRequestDTO alertRequestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(alertService.getPaginatedAlert(alertRequestDTO));
    }
}
