package com.in2it.cats.workstation.controller;


import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.model.EventRequestDTO;
import com.in2it.cats.workstation.service.ElasticService;
import com.in2it.cats.workstation.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.concurrent.*;


@Controller
public class NotificationController {

    private final Map<String, ScheduledFuture<?>> scheduledFutureMap = new ConcurrentHashMap<>();
    private final Map<String, ScheduledExecutorService> scheduledExecutorMap = new ConcurrentHashMap<>();

    @Autowired
    ElasticService elasticService;

    @Autowired
    EventService eventService;

    @MessageMapping("/log-live-data/{userId}")
    public String getNotificationCount(@DestinationVariable String userId, ElasticDTO elasticDTO, @Header("simpSessionId") String sessionId) {

        boolean pause = elasticDTO.isPause();

        ScheduledExecutorService schedulerExecutor = null;
        ScheduledFuture<?> scheduledFuture = null;
        if (scheduledExecutorMap.containsKey(userId) && scheduledFutureMap.containsKey(userId)) {
            scheduledFuture = scheduledFutureMap.get(userId);
            schedulerExecutor = scheduledExecutorMap.get(userId);

            if (pause) {
                scheduledFuture.cancel(true);
                schedulerExecutor.shutdown();
                scheduledExecutorMap.remove(userId);
                scheduledFutureMap.remove(userId);
            } else {
                scheduledFuture.cancel(true);
                Runnable task = () -> elasticService.getLiveData(elasticDTO, userId,sessionId);
                scheduledFuture = schedulerExecutor.scheduleWithFixedDelay(task, 0, 3, TimeUnit.SECONDS);
                scheduledFutureMap.put(userId, scheduledFuture);
            }
        } else {
            schedulerExecutor = Executors.newSingleThreadScheduledExecutor();
            scheduledExecutorMap.put(userId, schedulerExecutor);
            Runnable task = () -> elasticService.getLiveData(elasticDTO, userId,sessionId);
            scheduledFuture = schedulerExecutor.scheduleWithFixedDelay(task, 0, 3, TimeUnit.SECONDS);
            scheduledFutureMap.put(userId, scheduledFuture);
        }
        return "call successfully";
    }
}
