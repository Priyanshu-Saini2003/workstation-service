package com.in2it.cats.workstation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.controller.NotificationController;
import com.in2it.cats.workstation.model.ElasticDTO;
import com.in2it.cats.workstation.service.ElasticService;
import com.in2it.cats.workstation.service.EventService;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

	@InjectMocks
	private NotificationController controller;

	@Mock
	private ElasticService elasticService;

	@Mock
	private EventService eventService;

	@Test
	void testGetNotificationCount_firstTimeScheduler() {

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(false);

		String result = controller.getNotificationCount("user1", dto, "session123");

		assertEquals("call successfully", result);
	}

	@Test
	void testGetNotificationCount_pauseStopsScheduler() throws Exception {

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(false);

		controller.getNotificationCount("user2", dto, "session123");

		ElasticDTO pauseDTO = new ElasticDTO();
		pauseDTO.setPause(true);

		String result = controller.getNotificationCount("user2", pauseDTO, "session123");

		assertEquals("call successfully", result);
	}

	@Test
	void testGetNotificationCount_resumeScheduler() {

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(false);

		controller.getNotificationCount("user3", dto, "session123");

		ElasticDTO resumeDTO = new ElasticDTO();
		resumeDTO.setPause(false);

		String result = controller.getNotificationCount("user3", resumeDTO, "session123");

		assertEquals("call successfully", result);
	}

	@Test
	void testGetNotificationCount_multipleUsers() {

		ElasticDTO dto = new ElasticDTO();
		dto.setPause(false);

		String res1 = controller.getNotificationCount("userA", dto, "sessA");
		String res2 = controller.getNotificationCount("userB", dto, "sessB");

		assertEquals("call successfully", res1);
		assertEquals("call successfully", res2);
	}

	
}
