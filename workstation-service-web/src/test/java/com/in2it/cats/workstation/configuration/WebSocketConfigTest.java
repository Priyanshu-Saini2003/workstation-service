package com.in2it.cats.workstation.configuration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.StompWebSocketEndpointRegistration;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebSocketConfigTest {

    @Mock
    private MessageBrokerRegistry messageBrokerRegistry;

    @Mock
    private StompEndpointRegistry stompEndpointRegistry;

    @Mock
    private StompWebSocketEndpointRegistration stompRegistration;

    private final WebSocketConfig webSocketConfig = new WebSocketConfig();

    @Test
    void shouldConfigureMessageBroker() {
        // when
        webSocketConfig.configureMessageBroker(messageBrokerRegistry);

        // then
        verify(messageBrokerRegistry, times(1))
                .enableSimpleBroker("/topic");
        verify(messageBrokerRegistry, times(1))
                .setApplicationDestinationPrefixes("/app");
    }

    @Test
    void shouldRegisterStompEndpointWithSockJs() {
        // given
        when(stompEndpointRegistry.addEndpoint("/ws"))
                .thenReturn(stompRegistration);

        // when
        webSocketConfig.registerStompEndpoints(stompEndpointRegistry);

        // then
        verify(stompEndpointRegistry, times(1))
                .addEndpoint("/ws");
        verify(stompRegistration, times(1))
                .withSockJS();
    }
}

