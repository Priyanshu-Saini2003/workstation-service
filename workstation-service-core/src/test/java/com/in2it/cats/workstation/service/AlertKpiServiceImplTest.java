package com.in2it.cats.workstation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.doubleThat;
import static org.mockito.Mockito.doThrow;

import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.constants.Constants;
import com.in2it.cats.workstation.serviceImpl.AlertKpiServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AlertKpiServiceImplTest {
	@Spy
	@InjectMocks
	private AlertKpiServiceImpl alertKpiServiceImpl;

	@Test
	void testgetOperationalEfficiencyKpis() {

		long startTime = 1700000000000L;
		long endTime = 1700003600000L;

		Map<String, Object> result = alertKpiServiceImpl.getOperationalEfficiencyKpis(startTime, endTime);

		assertNotNull(result);
		assertEquals(Constants.OPERATIONAL_EFFICIENCY, result.get(Constants.TITLE));
		assertEquals(true, result.get(Constants.CHECKED));
	}

	@Test
	void testgetAlertQualityAndAccuracyKpis()
	{
		long startTime = 1700000000000L;
		long endTime = 1700003600000L;
		Map<String, Object> result = alertKpiServiceImpl.getAlertQualityAndAccuracyKpis(startTime, endTime);
		assertNotNull(result);
		
	}
	
	@Test
	void testGetOperationalEfficiencyKpisCoverCatchBlock() {
     
	    doThrow(new RuntimeException("fail"))
	           .when(alertKpiServiceImpl)
	            .getIndexDocumentCount(anyString(), any());

	    long start = System.currentTimeMillis() - 1000;
	    long end = System.currentTimeMillis();

	    Map<String, Object> result =
	            alertKpiServiceImpl.getOperationalEfficiencyKpis(start, end);

	    assertNotNull(result); 
	}
	
	@Test
	void testCalculatePercentageDifference() throws Exception {

	    Method method = AlertKpiServiceImpl.class
	            .getDeclaredMethod("calculatePercentageDifference", double.class, double.class);
	    method.setAccessible(true);

	    double result =
	            (double) method.invoke(alertKpiServiceImpl, 2.5, 4.5);

	    assertEquals(-44.44, result, 0.01); 
	}



}
