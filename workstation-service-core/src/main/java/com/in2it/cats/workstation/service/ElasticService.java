package com.in2it.cats.workstation.service;

import com.corundumstudio.socketio.SocketIOClient;
import com.in2it.cats.workstation.model.ElasticDTO;

public interface ElasticService {
    void getLiveData(ElasticDTO elasticDTO,String userId,String sessionId);

}
