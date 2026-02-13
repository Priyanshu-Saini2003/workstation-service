package com.in2it.cats.workstation.service;

import java.util.List;

import com.in2it.cats.workstation.model.ResponseDTO;

public interface SeverityGraphService {

	ResponseDTO getAllSeverityCount(List<String> indexIds); 
}
