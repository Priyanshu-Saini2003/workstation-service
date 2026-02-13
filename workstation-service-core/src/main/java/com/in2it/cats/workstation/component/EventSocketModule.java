package com.in2it.cats.workstation.component;

import com.cats.acl.token.client.util.CatsACLToken;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.DataListener;
import com.in2it.cats.workstation.model.EventMessage;
import com.in2it.cats.workstation.model.EventRequestDTO;
import com.in2it.cats.workstation.service.EventService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

@Component
@EnableScheduling
public class EventSocketModule implements RoomSchedulerManager {
    private static final Logger LOG = LogManager.getLogger(EventSocketModule.class);

    private final Map<String, ScheduledFuture<?>> scheduledFutureMap = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lastHeartbeat =
            new ConcurrentHashMap<>();

    private final Set<String> runningRooms = ConcurrentHashMap.newKeySet();
    @Autowired
    private ScheduledExecutorService socketScheduler;
    @Autowired
    private ExecutorService esExecutor;

    private final SocketIOServer server;
    private final EventService eventService;

    public EventSocketModule(SocketIOServer server, EventService eventService) {
        this.server = server;
        this.eventService = eventService;
        server.addEventListener("send_event_message", EventMessage.class, onChatReceived());
    }

    private DataListener<EventMessage> onChatReceived() {
        return (senderClient, data, ackSender) -> {
            String roomId = data.getRoom();

            LOG.info("room id for events : {}", roomId);
            EventRequestDTO eventRequestDTO = data.getEventRequestDTO();
            LOG.info("eventRequestDTO dto for events  : {}", eventRequestDTO.toString());

            if (eventRequestDTO == null) {
                LOG.warn("eventRequestDTO missing for room {}", roomId);
                return;
            }

            if (eventRequestDTO.isPause()) {
                stopScheduler(roomId);
                return;
            }

            startOrReplaceScheduler(roomId, eventRequestDTO);
        };
    }

    private void startOrReplaceScheduler(String roomId, EventRequestDTO eventRequestDTO) {

        scheduledFutureMap.compute(roomId, (key, oldFuture) -> {

            if (oldFuture != null) {
                oldFuture.cancel(false);
            }

            Runnable triggerTask = () -> {
                lastHeartbeat.put(roomId, LocalDateTime.now());

                esExecutor.submit(() ->
                        fetchAndSendSafe(roomId, eventRequestDTO)
                );
            };

            return socketScheduler.scheduleWithFixedDelay(
                    triggerTask, 0, 3, TimeUnit.SECONDS
            );
        });
    }

    private void fetchAndSendSafe(String roomId, EventRequestDTO eventRequestDTO) {

        if (!runningRooms.add(roomId)) {
            return; // Previous execution still running
        }

        try {
            Map<String, Object> response = eventService.getEventData(roomId, eventRequestDTO);
            server.getRoomOperations(roomId)
                    .sendEvent("get_event_message", response);
        } catch (Exception e) {
            LOG.error("Error fetching data for room {}", roomId, e);
        } finally {
            runningRooms.remove(roomId);
        }
    }

    @Override
    public void stopScheduler(String roomId) {

        ScheduledFuture<?> future = scheduledFutureMap.remove(roomId);
        if (future != null) {
            future.cancel(false);
        }

        lastHeartbeat.remove(roomId);
        runningRooms.remove(roomId);
    }


    @Scheduled(fixedRateString = "${scheduler.terminate.millis}")
    public void schedulerTermination() {

        LocalDateTime now = LocalDateTime.now();

        lastHeartbeat.forEach((roomId, lastRun) -> {

            long idleMinutes = Duration.between(lastRun, now).toMinutes();
            boolean hasClients =
                    !server.getRoomOperations(roomId).getClients().isEmpty();

            if (idleMinutes >= 15 && !hasClients) {
                LOG.warn("Stopping idle scheduler for room {}", roomId);
                stopScheduler(roomId);
            }
        });
    }

}
