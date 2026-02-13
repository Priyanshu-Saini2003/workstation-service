package com.in2it.cats.workstation.configuration;

import com.cats.acl.token.client.util.CatsACLToken;
import com.cats.acl.token.client.util.CatsTokenResponse;
import com.corundumstudio.socketio.AuthorizationListener;
import com.corundumstudio.socketio.AuthorizationResult;
import com.corundumstudio.socketio.HandshakeData;
import com.corundumstudio.socketio.SocketIOServer;
import com.in2it.cats.workstation.exception.CatsCustomException;
import com.in2it.cats.workstation.serviceImpl.SocketServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration
public class SocketIOConfig {

    private static final Logger LOG = LogManager.getLogger(SocketIOConfig.class);

    @Value("${socket-server.host}")
    private String host;

    @Value("${socket-server.port}")
    private Integer port;

    @Autowired
    private CatsACLToken jwtUtils;

    @Bean
    public SocketIOServer socketIOServer() {
        com.corundumstudio.socketio.Configuration config = new com.corundumstudio.socketio.Configuration();
        config.setHostname(host);
        config.setPort(port);
        config.setAuthorizationListener(new AuthorizationListener() {
            @Override
            public AuthorizationResult getAuthorizationResult(HandshakeData handshakeData) {
                String token = handshakeData.getSingleUrlParam("token");
                token = token != null ? URLDecoder.decode(token, StandardCharsets.UTF_8) : null;


                if (token == null || token.isEmpty()) {
                    return AuthorizationResult.FAILED_AUTHORIZATION;
                }
                try {
                    LOG.info("Received Token: {}", token);
                    CatsTokenResponse tokenResponse = jwtUtils.validateACLToken(token);
                    if (tokenResponse == null || !tokenResponse.getResponseCode().equalsIgnoreCase(HttpStatus.OK.toString())) {
                        return AuthorizationResult.FAILED_AUTHORIZATION;
                    }
                } catch (CatsCustomException e) {
                    return AuthorizationResult.FAILED_AUTHORIZATION;
                }
                return AuthorizationResult.SUCCESSFUL_AUTHORIZATION;
            }
        });
        return new SocketIOServer(config);
    }

}
