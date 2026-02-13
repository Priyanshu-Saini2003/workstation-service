package com.in2it.cats.workstation.component;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.DataListener;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.Message;
import com.in2it.cats.workstation.service.SocketService;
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
public class SocketModule implements RoomSchedulerManager {
    private static final Logger LOG = LogManager.getLogger(SocketModule.class);
    private final Map<String, ScheduledFuture<?>> scheduledFutureMap = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lastHeartbeat =
            new ConcurrentHashMap<>();

    private final Set<String> runningRooms = ConcurrentHashMap.newKeySet();
    @Autowired
    private ScheduledExecutorService socketScheduler;
    @Autowired
    private ExecutorService esExecutor;

    private final SocketIOServer server;
    private final SocketService socketService;


    public SocketModule(SocketIOServer server, SocketService socketService) {
        this.server = server;
        this.socketService = socketService;
        server.addEventListener("send_message", Message.class, onChatReceived());
    }

    private DataListener<Message> onChatReceived() {
        return (senderClient, data, ackSender) -> {

            String roomId = data.getRoom();

            LOG.info("room id for logs : {}", roomId);
            ElasticDTO elasticDTO = data.getElasticDTO();
            LOG.info("elastic dto for logs  : {}", elasticDTO.toString());

            if (elasticDTO == null) {
                LOG.warn("ElasticDTO missing for room {}", roomId);
                return;
            }

            if (elasticDTO.isPause()) {
                stopScheduler(roomId);
                return;
            }

            startOrReplaceScheduler(roomId, elasticDTO);
        };
    }

    private void startOrReplaceScheduler(String roomId, ElasticDTO elasticDTO) {

        scheduledFutureMap.compute(roomId, (key, oldFuture) -> {

            if (oldFuture != null) {
                oldFuture.cancel(false);
            }

            Runnable triggerTask = () -> {
                lastHeartbeat.put(roomId, LocalDateTime.now());

                esExecutor.submit(() ->
                        fetchAndSendSafe(roomId, elasticDTO)
                );
            };

            return socketScheduler.scheduleWithFixedDelay(
                    triggerTask, 0, 3, TimeUnit.SECONDS
            );
        });
    }


    private void fetchAndSendSafe(String roomId, ElasticDTO elasticDTO) {

        if (!runningRooms.add(roomId)) {
            return; // Previous execution still running
        }

        try {
            Map<String, Object> response = socketService.getLiveData(elasticDTO, roomId);
            server.getRoomOperations(roomId)
                    .sendEvent("get_message", response);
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