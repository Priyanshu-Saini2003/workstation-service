package com.in2it.cats.workstation.elastic.module.configuration;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LocalDateAndTimeUtils {

    private static final DateTimeFormatter FORMATTER_1 = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    private static final DateTimeFormatter FORMATTER_2 = DateTimeFormatter.ofPattern("yyyy-MMM-dd HH:mm:ss");
    private static final DateTimeFormatter FORMATTER_3 = DateTimeFormatter.ofPattern("MMM-dd-yyyy");
    private static final DateTimeFormatter FORMATTER_4 = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter FORMATTER_5 = DateTimeFormatter.ofPattern("MMM dd yyyy HH:mm:ss.SSS").withZone(ZoneId.of("UTC"));
    private static final DateTimeFormatter FORMATTER_6 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.systemDefault());
    private static final DateTimeFormatter FORMATTER_8 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneId.of("UTC"));
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FORMATTER_9 = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a", Locale.ENGLISH);
    public static String locatDateAndTime_1(LocalDateTime localDateTime) {
        return FORMATTER_1.format(localDateTime);
    }

    public static String locatDateAndTime_2(LocalDateTime localDateTime) {
        return FORMATTER_2.format(localDateTime);
    }

    public static String locatDateAndTime_3(LocalDateTime localDateTime) {
        return FORMATTER_3.format(localDateTime);
    }

    public static String locatDateAndTime_4(LocalDateTime localDateTime) {
        return FORMATTER_4.format(localDateTime);
    }

    public static String locatDateAndTime_5(String timestamp) {
        if (!timestamp.endsWith("Z")) {
            timestamp = timestamp + "Z";
        }

        Instant instant = Instant.parse(timestamp);
        LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        return FORMATTER_5.format(dateTime);
    }

    public static String locatDateAndTime_6(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        return FORMATTER_6.format(instant);
    }

    public static String locatDateAndTime_7(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        return FORMATTER_8.format(instant);
    }

    public static String locatDateAndTime(LocalDateTime localDateTime) {
        return FORMATTER.format(localDateTime);
    }

    public static String localDateAndTime_9(String timestamp) {
        OffsetDateTime odt = OffsetDateTime.parse(timestamp);
        return odt.format(FORMATTER_9);
    }

    public static String localDateAndTime_8(String timestamp) {
        OffsetDateTime odt = OffsetDateTime.parse(timestamp);
        return odt.format(FORMATTER_8);
    }


}
