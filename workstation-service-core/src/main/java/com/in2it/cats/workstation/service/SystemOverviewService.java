package com.in2it.cats.workstation.service;

import com.in2it.cats.workstation.model.DomainResponseDTO;
import com.in2it.cats.workstation.model.OverviewRequestDTO;
import com.in2it.cats.workstation.model.RequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;

import java.util.List;
import java.io.IOException;

public interface SystemOverviewService {

    ResponseDTO getTotalAction(long startTime, long endTime);

    ResponseDTO getNoiseReduction(long startTime, long endTime);

	ResponseDTO getTotalAlarm(long startTime, long endTime);

	ResponseDTO getTotalIncident(long startTime, long endTime);

	ResponseDTO getOpenIncident(long startTime, long endTime);

    ResponseDTO getTotalLogsDetails(long startTime, long endTime);

    ResponseDTO getTotalEventsDetails(long startTime, long endTime);

    ResponseDTO getTechnologyOverview(OverviewRequestDTO overviewRequestDTO);

    ResponseDTO getDomains (long startTime, long endTime);

    ResponseDTO groupByConnectionName(RequestDTO requestDTO) throws IOException;

    ResponseDTO logSchemaCompliance(RequestDTO requestDTO) throws IOException;

}
