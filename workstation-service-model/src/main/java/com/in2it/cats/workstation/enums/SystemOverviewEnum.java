package com.in2it.cats.workstation.enums;

public enum SystemOverviewEnum {
    TOTAL_LOGS("Total Logs"),
    TOTAL_EVENTS("Total Events"),
    TOTAL_ALERTS("Total Alerts"),
    TOTAL_INCIDENTS("Total Incidents"),
    TOTAL_ACTIONS("Total Actions"),
    OPEN_INCIDENTS("Open Incidents"),
    NOISE_REDUCTION("Noise Reduction");


    private final String value;

    SystemOverviewEnum(String value) {
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static SystemOverviewEnum fromValue(String value) {
        for (SystemOverviewEnum index : values()) {
            if (index.getValue().equalsIgnoreCase(value)) {
                return index;
            }
        }
        throw new IllegalArgumentException("Invalid index: " + value);
    }
}
