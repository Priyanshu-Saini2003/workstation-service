package com.in2it.cats.workstation.enums;

public enum AlertStatusEnum{
    NEW("New"),
    ACKNOWLEDGED("Acknowledged"),
    RESOLVED("Resolved");

    private final String value;

    AlertStatusEnum(String value) {
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static AlertStatusEnum fromValue(String value) {
        for (AlertStatusEnum alertStatus : values()) {
            if (alertStatus.getValue().equalsIgnoreCase(value)) {
                return alertStatus;
            }
        }
        throw new IllegalArgumentException("Invalid index: " + value);
    }
}
