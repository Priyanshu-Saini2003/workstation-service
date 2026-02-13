package com.in2it.cats.workstation.service;


import java.util.Map;

import com.in2it.cats.workstation.model.*;

public interface EventService {
	ResponseDTO getClassificationOverview( String eventId, String schemaName);

    Map<String, Object>  getEventData(String room, EventRequestDTO eventRequestDTO);

    ResponseDTO classifiedAndUnClassifiedPercentage(PieChartSpecificDTO requestData);

    ResponseDTO eventGraphRepresentation(PieChartSpecificDTO requestData, Integer interval);

    ResponseDTO eventToAlertFunnel(PieChartSpecificDTO pieChartSpecificDTO);

    Map<String, Object> sourceBreakdown(PieChartSpecificDTO pieChartSpecificDTO);

    Map<String,Object> eventVolumeTrends(PieChartSpecificDTO pieChartSpecificDTO, Integer interval);
    
    ResponseDTO saveQuery(QueryDTO dto);
    
    ResponseDTO isUniqueQueryName(String queryName);
    
    ResponseDTO getAllQuery();
    
    ResponseDTO getSimilarEvents(String eventId, int page, int size);

    ResponseDTO saveAndUpdateCustomView(CustomViewDTO customView);

    ResponseDTO getEventHeaderWithCount();
    
    ResponseDTO getEventHeaderWithData(EventHeaderDataDTO eventHeaderDataDTO );

    ResponseDTO getCustomView(String id);

    ResponseDTO getCustomViewDropDown();

    ResponseDTO validateViewName(String viewName);

    ResponseDTO getEventGroupDetails(String eventId);

    ResponseDTO getIServeCiDetails(String eventId, String schemaName);

    Map<String,Object> getLogIngestionVolumes(LogDashboardRequestDTO logDashboardRequestDTO, Integer interval);

    Map<String, Object> getActiveLogPercentage(LogDashboardRequestDTO request,int intervalSeconds);

    Map<String, Object> getEventLog(EventLogRequestDTO eventRequestDTO);

}

