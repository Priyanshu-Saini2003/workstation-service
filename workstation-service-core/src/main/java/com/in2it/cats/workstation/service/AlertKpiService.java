package com.in2it.cats.workstation.service;

import java.util.Map;

public interface AlertKpiService {
    Map<String, Object> getOperationalEfficiencyKpis(long startTime, long endTime);

    Map<String, Object> getAlertQualityAndAccuracyKpis(long startTime, long endTime);
}
