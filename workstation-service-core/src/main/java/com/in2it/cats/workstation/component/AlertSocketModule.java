package com.in2it.cats.workstation.component;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.DataListener;
import com.in2it.cats.workstation.model.AlertMessage;
import com.in2it.cats.workstation.model.AlertRequestDTO;
import com.in2it.cats.workstation.service.AlertService;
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
public class AlertSocketModule implements RoomSchedulerManager {

    private static final Logger LOG = LogManager.getLogger(AlertSocketModule.class);

    private final Map<String, ScheduledFuture<?>> scheduledFutureMap = new ConcurrentHashMap<>();

    private final Map<String, LocalDateTime> lastHeartbeat =
            new ConcurrentHashMap<>();

    private final Set<String> runningRooms = ConcurrentHashMap.newKeySet();
    @Autowired
    private ScheduledExecutorService socketScheduler;
    @Autowired
    private ExecutorService esExecutor;

    private final SocketIOServer server;
    private final AlertService alertService;

    public AlertSocketModule(SocketIOServer server, AlertService alertService) {
        this.server = server;
        this.alertService = alertService;
        server.addEventListener("send_alert_message", AlertMessage.class, onChatReceived());
    }

    private DataListener<AlertMessage> onChatReceived() {
        return (senderClient, data, ackSender) -> {

            String roomId = data.getRoom();

            LOG.info("room id for alerts : {}", roomId);
            AlertRequestDTO alertRequestDTO = data.getAlertRequestDTO();
            LOG.info("alertRequestDTO dto for alerts  : {}", alertRequestDTO.toString());

            if (alertRequestDTO == null) {
                LOG.warn("alertRequestDTO missing for room {}", roomId);
                return;
            }

            if (alertRequestDTO.isPause()) {
                stopScheduler(roomId);
                return;
            }

            startOrReplaceScheduler(roomId, alertRequestDTO);
        };
    }


    private void startOrReplaceScheduler(String roomId, AlertRequestDTO alertRequestDTO) {

        scheduledFutureMap.compute(roomId, (key, oldFuture) -> {

            if (oldFuture != null) {
                oldFuture.cancel(false);
            }

            Runnable triggerTask = () -> {
                lastHeartbeat.put(roomId, LocalDateTime.now());

                esExecutor.submit(() ->
                        fetchAndSendSafe(roomId, alertRequestDTO)
                );
            };

            return socketScheduler.scheduleWithFixedDelay(
                    triggerTask, 0, 3, TimeUnit.SECONDS
            );
        });
    }


    private void fetchAndSendSafe(String roomId, AlertRequestDTO alertRequestDTO) {

        if (!runningRooms.add(roomId)) {
            return; // Previous execution still running
        }

        try {
            Map<String, Object> response = alertService.getAlertData(roomId, alertRequestDTO);
            server.getRoomOperations(roomId)
                    .sendEvent("get_alert_message", response);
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
