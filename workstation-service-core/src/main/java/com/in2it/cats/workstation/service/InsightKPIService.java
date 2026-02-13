package com.in2it.cats.workstation.service;

import com.in2it.cats.workstation.model.ResponseDTO;

import java.util.List;

public interface InsightKPIService {
    ResponseDTO getRealTimeLine(Long startTime, Long endTime, Long interval, List<String> schemaName);
    ResponseDTO getDeviceCountBar(Long startTime, Long endTime, List<String> schemaName);
    ResponseDTO getTopTenCategories(Long startTime, Long endTime, List<String> schemaName);
    
}
