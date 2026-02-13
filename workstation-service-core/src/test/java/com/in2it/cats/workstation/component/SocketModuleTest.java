package com.in2it.cats.workstation.component;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.Message;
import com.in2it.cats.workstation.service.SocketService;

@ExtendWith(MockitoExtension.class) 
class SocketModuleTest {

	@Mock
	private SocketIOServer server;
	@Mock
	ExecutorService esExecutor;

	@Mock
	ScheduledFuture<?> scheduledFuture;
	@Mock
	private SocketService socketService;
	@Mock
	private ScheduledExecutorService socketScheduler;
	@Mock
	private com.corundumstudio.socketio.BroadcastOperations roomOps;
	@Spy
	@InjectMocks
	private SocketModule module;

	@Test
	void testFetchAndSendLiveData() throws Exception {

		Field runningRoomsField = SocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, ConcurrentHashMap.newKeySet());

		when(server.getRoomOperations(anyString())).thenReturn(roomOps);
		when(socketService.getLiveData(any(), anyString())).thenReturn(Map.of("status", "ok"));

		Method method = SocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class, ElasticDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new ElasticDTO());

		verify(socketService).getLiveData(any(), eq("room1"));
		verify(roomOps).sendEvent(eq("get_message"), any());
	}

	@Test
	void testStartScheduler_whenPauseFalse() throws Exception {

		Field schedulerField = SocketModule.class.getDeclaredField("socketScheduler");
		schedulerField.setAccessible(true);
		schedulerField.set(module, socketScheduler);

		Field executorField = SocketModule.class.getDeclaredField("esExecutor");
		executorField.setAccessible(true);
		executorField.set(module, esExecutor);

		when(socketScheduler.scheduleWithFixedDelay(any(Runnable.class), anyLong(), anyLong(), any()))
				.thenReturn((ScheduledFuture) scheduledFuture);

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(false);

		Message message = new Message();
		message.setRoom("room1");
		message.setElasticDTO(dto);

		Method method = SocketModule.class.getDeclaredMethod("onChatReceived");
		method.setAccessible(true);

		DataListener<Message> listener = (DataListener<Message>) method.invoke(module);

		listener.onData(null, message, null);

		verify(socketScheduler).scheduleWithFixedDelay(any(Runnable.class), eq(0L), eq(3L), eq(TimeUnit.SECONDS));
	}

	@Test
	void testStopScheduler_whenPauseTrue() throws Exception {

		Field schedulerField = SocketModule.class.getDeclaredField("socketScheduler");
		schedulerField.setAccessible(true);
		schedulerField.set(module, socketScheduler);

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(true);

		Message message = new Message();
		message.setRoom("room1");
		message.setElasticDTO(dto);

		Method method = SocketModule.class.getDeclaredMethod("onChatReceived");
		method.setAccessible(true);

		@SuppressWarnings("unchecked")
		DataListener<Message> listener = (DataListener<Message>) method.invoke(module);

		listener.onData(null, message, null);

		verify(socketScheduler, never()).scheduleWithFixedDelay(any(), anyLong(), anyLong(), any());
	}

	@Test
	void testNotExecuteIfRoomAlreadyRunning() throws Exception {

		Set<String> runningRooms = ConcurrentHashMap.newKeySet();
		runningRooms.add("room1");

		Field runningRoomsField = SocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, runningRooms);

		Method method = SocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class, ElasticDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new ElasticDTO());
 
		verifyNoInteractions(socketService);
	}

	@Test
	void shouldHandleExceptionGracefully() throws Exception {

		Field runningRoomsField = SocketModule.class.getDeclaredField("runningRooms");
		runningRoomsField.setAccessible(true);
		runningRoomsField.set(module, ConcurrentHashMap.newKeySet());

		when(socketService.getLiveData(any(), anyString())).thenThrow(new RuntimeException("fail"));

		Method method = SocketModule.class.getDeclaredMethod("fetchAndSendSafe", String.class, ElasticDTO.class);
		method.setAccessible(true);

		method.invoke(module, "room1", new ElasticDTO());

		verify(socketService).getLiveData(any(), eq("room1"));
	}

	@Test
	void shouldStopSchedulerWhenIdleAndNoClients() throws Exception {

		Map<String, LocalDateTime> heartbeat = new ConcurrentHashMap<>();
		heartbeat.put("room1", LocalDateTime.now().minusMinutes(20));

		Field heartbeatField = SocketModule.class.getDeclaredField("lastHeartbeat");
		heartbeatField.setAccessible(true);
		heartbeatField.set(module, heartbeat);

		when(server.getRoomOperations("room1")).thenReturn(roomOps);
		when(roomOps.getClients()).thenReturn(Set.of());

		module.schedulerTermination();

		verify(module).stopScheduler("room1");
	}
}
