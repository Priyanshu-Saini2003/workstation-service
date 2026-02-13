package com.in2it.cats.workstation.service;


import java.io.IOException;

import org.springframework.stereotype.Service;

import com.in2it.cats.workstation.model.DocCountOnConnectionDTO;
import com.in2it.cats.workstation.model.LogsGraphRequestDTO;
import com.in2it.cats.workstation.model.ResponseDTO;

@Service
public interface WorkStationInsightsService {

	 ResponseDTO getDataOnConnection(DocCountOnConnectionDTO indicesDTO)  throws IOException;
	 ResponseDTO getCurrentAndHistoricalLogs(LogsGraphRequestDTO request);
}
