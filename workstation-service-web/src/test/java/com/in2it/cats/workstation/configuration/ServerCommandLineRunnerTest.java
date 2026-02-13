package com.in2it.cats.workstation.configuration;

import com.corundumstudio.socketio.SocketIOServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServerCommandLineRunnerTest {

    @Mock
    private SocketIOServer socketIOServer;

    @InjectMocks
    private ServerCommandLineRunner runner;

    @Test
    void run_shouldStartSocketServer() throws Exception {
        // when
        runner.run();

        // then
        verify(socketIOServer, times(1)).start();
    }
}
