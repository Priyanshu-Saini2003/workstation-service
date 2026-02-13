package com.in2it.cats.workstation.configuration;

import com.cats.acl.token.client.util.CatsACLToken;
import com.cats.acl.token.client.util.CatsTokenResponse;
import com.corundumstudio.socketio.AuthorizationListener;
import com.corundumstudio.socketio.AuthorizationResult;
import com.corundumstudio.socketio.HandshakeData;
import com.corundumstudio.socketio.SocketIOServer;
import com.in2it.cats.workstation.exception.CatsCustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocketIOConfigTest {

    @InjectMocks
    private SocketIOConfig socketIOConfig;

    @Mock
    private CatsACLToken jwtUtils;

    @Mock
    private HandshakeData handshakeData;

    private AuthorizationListener authorizationListener;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(socketIOConfig, "host", "localhost");
        ReflectionTestUtils.setField(socketIOConfig, "port", 9092);

        SocketIOServer server = socketIOConfig.socketIOServer();
        authorizationListener =
                (AuthorizationListener) ReflectionTestUtils.getField(
                        ReflectionTestUtils.getField(server, "configuration"),
                        "authorizationListener"
                );
    }

    @Test
    void shouldFailWhenTokenIsMissing() {
        when(handshakeData.getSingleUrlParam("token")).thenReturn(null);

        AuthorizationResult result =
                authorizationListener.getAuthorizationResult(handshakeData);

        assertEquals(AuthorizationResult.FAILED_AUTHORIZATION, result);
    }

    @Test
    void shouldFailWhenTokenIsEmpty() {
        when(handshakeData.getSingleUrlParam("token")).thenReturn("");

        AuthorizationResult result =
                authorizationListener.getAuthorizationResult(handshakeData);

        assertEquals(AuthorizationResult.FAILED_AUTHORIZATION, result);
    }

    @Test
    void shouldFailWhenTokenIsInvalid() throws Exception {
        when(handshakeData.getSingleUrlParam("token")).thenReturn("invalidToken");

        CatsTokenResponse response = mock(CatsTokenResponse.class);
        when(response.getResponseCode()).thenReturn("401");
        when(jwtUtils.validateACLToken(anyString())).thenReturn(response);

        AuthorizationResult result =
                authorizationListener.getAuthorizationResult(handshakeData);

        assertEquals(AuthorizationResult.FAILED_AUTHORIZATION, result);
    }

    @Test
    void shouldFailWhenExceptionIsThrown() throws Exception {
        when(handshakeData.getSingleUrlParam("token")).thenReturn("badToken");

        when(jwtUtils.validateACLToken(anyString()))
                .thenThrow(new CatsCustomException(new Exception(),"Invalid token",""));

        AuthorizationResult result =
                authorizationListener.getAuthorizationResult(handshakeData);

        assertEquals(AuthorizationResult.FAILED_AUTHORIZATION, result);
    }

    @Test
    void shouldAuthorizeWhenTokenIsValid() throws Exception {
        when(handshakeData.getSingleUrlParam("token")).thenReturn("validToken");

        CatsTokenResponse response = mock(CatsTokenResponse.class);
        when(response.getResponseCode()).thenReturn(HttpStatus.OK.toString());
        when(jwtUtils.validateACLToken(anyString())).thenReturn(response);

        AuthorizationResult result =
                authorizationListener.getAuthorizationResult(handshakeData);

        assertEquals(AuthorizationResult.SUCCESSFUL_AUTHORIZATION, result);
    }
}
