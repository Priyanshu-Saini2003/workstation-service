package com.in2it.cats.workstation.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.doubleThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.DataListener;
import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.model.AlertMessage;
import com.in2it.cats.workstation.model.AlertRequestDTO;
import com.in2it.cats.workstation.service.AlertService;
import com.in2it.cats.workstation.serviceImpl.AlertKpiServiceImpl;
@ExtendWith(MockitoExtension.class)
class AlertSocketModuleTest {

	@Mock
	SocketIOServer server;

	@Mock
	AlertService alertService;

	@Mock
	ScheduledExecutorService socketScheduler;

	@Mock
	ExecutorService esExecutor;

	@Mock
	ScheduledFuture<?> scheduledFuture;

	@Mock
	com.corundumstudio.socketio.BroadcastOperations roomOps;

	@InjectMocks
	private AlertSocketModule alertSocketModule;

	@Test
	void testStopScheduler() {

		alertSocketModule.stopScheduler("room1");

		verifyNoInteractions(alertService);
	}

	@Test
	void testStartScheduler_whenPauseFalse() throws Exception {

		AlertSocketModule module = new AlertSocketModule(server, alertService);

		Field schedulerField = AlertSocketModule.class.getDeclaredField("socketScheduler");
		schedulerField.setAccessible(true);
		schedulerField.set(module, socketScheduler);

		Field executorField = AlertSocketModule.class.getDeclaredField("esExecutor");
		executorField.setAccessible(true);
		executorField.set(module, esExecutor);

		lenient().when(server.getRoomOperations(anyString())).thenReturn(roomOps);
		when(socketScheduler.scheduleWithFixedDelay(any(Runnable.class), anyLong(), anyLong(), any()))
				.thenReturn((ScheduledFuture) scheduledFuture);

		AlertRequestDTO dto = new AlertRequestDTO();
		dto.setPause(false);

		AlertMessage message = new AlertMessage();
		message.setRoom("room1");
		message.setAlertRequestDTO(dto);

		Method method = AlertSocketModule.class.getDeclaredMethod("onChatReceived");
		method.setAccessible(true);

		DataListener<AlertMessage> listener = (DataListener<AlertMessage>) method.invoke(module);

		listener.onData(null, message, null);

		verify(socketScheduler).scheduleWithFixedDelay(any(Runnable.class), eq(0L), eq(3L), eq(TimeUnit.SECONDS));
	}

	@Test
	void testStopScheduler_whenPauseTrue() throws Exception {

		AlertSocketModule module = new AlertSocketModule(server, alertService);

		Field schedulerField = AlertSocketModule.class.getDeclaredField("socketScheduler");
		schedulerField.setAccessible(true);
		schedulerField.set(module, socketScheduler);

		Field executorField = AlertSocketModule.class.getDeclaredField("esExecutor");
		executorField.setAccessible(true);
		executorField.set(module, esExecutor);

		AlertRequestDTO dto = new AlertRequestDTO();
		dto.setPause(true);

		AlertMessage message = new AlertMessage();
		message.setRoom("room1");
		message.setAlertRequestDTO(dto);

		Method method = AlertSocketModule.class.getDeclaredMethod("onChatReceived");
		method.setAccessible(true);

		DataListener<AlertMessage> listener = (DataListener<AlertMessage>) method.invoke(module);

		listener.onData(null, message, null);

		verify(socketScheduler, never()).scheduleWithFixedDelay(any(), anyLong(), anyLong(), any());
	}

	@Test
	void testFetchAndSendEvent() throws Exception {

		AlertSocketModule module = new AlertSocketModule(server, alertService);

		Field runningRoomsField = AlertSocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, ConcurrentHashMap.newKeySet());

		when(server.getRoomOperations(anyString())).thenReturn(roomOps);
		when(alertService.getAlertData(anyString(), any())).thenReturn(Map.of("status", "ok"));

		Method method = AlertSocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class,
				AlertRequestDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new AlertRequestDTO());

		verify(alertService).getAlertData(eq("room1"), any());
		verify(roomOps).sendEvent(eq("get_alert_message"), any());
	}

	@Test
	void testNotExecuteIfRoomAlreadyRunning() throws Exception {

		AlertSocketModule module = new AlertSocketModule(server, alertService);

		Mockito.reset(server);

		Set<String> runningRooms = ConcurrentHashMap.newKeySet();
		runningRooms.add("room1");

		Field runningRoomsField = AlertSocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, runningRooms);

		Method method = AlertSocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class,
				AlertRequestDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new AlertRequestDTO());

		verifyNoInteractions(alertService);
		verifyNoInteractions(server);
	}

	@Test
	void testHandleExceptionGracefully() throws Exception {

		AlertSocketModule module = new AlertSocketModule(server, alertService);

		Field runningRoomsField = AlertSocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, ConcurrentHashMap.newKeySet());

		when(alertService.getAlertData(anyString(), any())).thenThrow(new RuntimeException("fail"));

		Method method = AlertSocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class,
				AlertRequestDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new AlertRequestDTO());

		verify(alertService).getAlertData(eq("room1"), any());
	}

	@Test
	void testStopSchedulerWhenIdleAndNoClients() throws Exception {

		AlertSocketModule module = Mockito.spy(new AlertSocketModule(server, alertService));

		Map<String, LocalDateTime> heartbeat = new ConcurrentHashMap<>();
		heartbeat.put("room1", LocalDateTime.now().minusMinutes(20));

		Field heartbeatField = AlertSocketModule.class.getDeclaredField("lastHeartbeat");
		heartbeatField.setAccessible(true);
		heartbeatField.set(module, heartbeat);

		when(server.getRoomOperations("room1")).thenReturn(roomOps);
		when(roomOps.getClients()).thenReturn(Set.of());

		module.schedulerTermination();

		verify(module).stopScheduler("room1");
	}
}
