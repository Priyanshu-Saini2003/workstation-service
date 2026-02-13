package com.in2it.cats.workstation.service;

import com.corundumstudio.socketio.SocketIOClient;
import com.in2it.cats.workstation.model.ElasticDTO;

import java.util.Map;

public interface SocketService {
    Map<String, Object> getLiveData(ElasticDTO elasticDTO, String room);
    Map<String, Object> getPaginatedLogs(ElasticDTO elasticDTO);
}
