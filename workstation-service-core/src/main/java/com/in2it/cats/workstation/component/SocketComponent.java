package com.in2it.cats.workstation.component;

import com.cats.acl.token.client.util.CatsACLToken;
import com.cats.acl.token.client.util.CatsTokenResponse;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.corundumstudio.socketio.listener.DisconnectListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Component
public class SocketComponent {
    private static final Logger LOG = LogManager.getLogger(SocketComponent.class);

    private final SocketIOServer socketIOServer;
    private final CatsACLToken jwtUtils;

    @Autowired
    private List<RoomSchedulerManager> schedulerManagers;

    @Autowired
    public SocketComponent(SocketIOServer socketIOServer, List<RoomSchedulerManager> schedulerManagers, CatsACLToken jwtUtils) {

        this.jwtUtils = jwtUtils;
        this.socketIOServer = socketIOServer;
        this.schedulerManagers = schedulerManagers;
        socketIOServer.addConnectListener(this::onConnected);
        socketIOServer.addDisconnectListener(this::onDisconnected);
    }

    private void onConnected(SocketIOClient client) {

        String token = client.getHandshakeData().getSingleUrlParam("token"); // Extract token from query param
        if (token == null || token.isEmpty()) {
            LOG.warn("Token is missing in the query parameters.");
            client.disconnect();
            return;
        }
        try {
            token = token != null ? URLDecoder.decode(token, String.valueOf(StandardCharsets.UTF_8)) : null;
        } catch (UnsupportedEncodingException e) {
            LOG.error("issue while converting it by urldecode");
            throw new RuntimeException(e);
        }
        CatsTokenResponse tokenResponse = jwtUtils.validateACLToken(token);
        if (tokenResponse == null || !tokenResponse.getResponseCode().equalsIgnoreCase(HttpStatus.OK.toString())) {
            //  socketIOServer.sendMessage(data.getRoom(), "get_message", senderClient, objectMapper.convertValue(tokenResponse, Map.class));
            client.disconnect();
            return;
        }


        String room = client.getHandshakeData().getSingleUrlParam("room");
        if (room != null) {
            client.joinRoom(room);
            LOG.info("Client {} connected to room {}", client.getSessionId(), room);
        }
    }

    private void onDisconnected(SocketIOClient client) {
//        String room = client.getHandshakeData().getSingleUrlParam("room");
//        if (room == null) return;
//
//        int clientsLeft = socketIOServer.getRoomOperations(room).getClients().size();
//
//        if (clientsLeft == 0) {
//            schedulerManagers.forEach(mgr -> mgr.stopScheduler(room));
//            LOG.info("Room {} empty, all schedulers stopped", room);
//        }
    }
}
