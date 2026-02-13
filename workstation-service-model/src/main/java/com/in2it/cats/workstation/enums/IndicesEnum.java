package com.in2it.cats.workstation.enums;

public enum IndicesEnum {

    EVENTS("events"),
    EVENTS_GRP("event_grp"),
    ALERTS("alerts"),
    CVE_VULNERABILITIES("cve_vulnerabilities"),
    VENDOR_DEVICE_DETAILS("vendor_device_details"),
    VENDOR_DEVICE_MAPPING_ERROR("vendor_device_mapping_error"),
    VENDOR_DEVICE_MAPPING_SUCCESS("vendor_device_mapping_success"),
    CONNECTION_DLQ("connection_dlq"),
    VENDOR_DEVICE_UPLOAD_CSV_STATUS("vendor_device_upload_csv_status");





    private final String value;

    IndicesEnum(String value) {
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static IndicesEnum fromValue(String value) {
        for (IndicesEnum index : values()) {
            if (index.getValue().equalsIgnoreCase(value)) {
                return index;
            }
        }
        throw new IllegalArgumentException("Invalid index: " + value);
    }
}
