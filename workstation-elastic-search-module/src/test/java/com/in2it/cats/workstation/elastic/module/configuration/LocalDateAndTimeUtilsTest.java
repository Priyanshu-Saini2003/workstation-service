package com.in2it.cats.workstation.elastic.module.configuration;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
@ExtendWith(MockitoExtension.class)
class LocalDateAndTimeUtilsTest {

    private LocalDateTime sampleDateTime() {
        return LocalDateTime.of(2025, 1, 28, 14, 30, 45);
    }

    @Test
    void testLocatDateAndTime_1() {
        String result = LocalDateAndTimeUtils.locatDateAndTime_1(sampleDateTime());
        assertEquals("28-Jan-2025 14:30", result);
    }

    @Test
    void testLocatDateAndTime_2() {
        String result = LocalDateAndTimeUtils.locatDateAndTime_2(sampleDateTime());
        assertEquals("2025-Jan-28 14:30:45", result);
    }

    @Test
    void testLocatDateAndTime_3() {
        String result = LocalDateAndTimeUtils.locatDateAndTime_3(sampleDateTime());
        assertEquals("Jan-28-2025", result);
    }

    @Test
    void testLocatDateAndTime_4() {
        String result = LocalDateAndTimeUtils.locatDateAndTime_4(sampleDateTime());
        assertEquals("28-Jan-2025", result);
    }

    @Test
    void testLocatDateAndTime_5_withZ() {
        String timestamp = "2025-01-28T10:30:45.000Z";
        String result = LocalDateAndTimeUtils.locatDateAndTime_5(timestamp);

        assertNotNull(result);
        assertTrue(result.contains("2025"));
    }

    @Test
    void testLocatDateAndTime_5_withoutZ() {
        String timestamp = "2025-01-28T10:30:45.000";
        String result = LocalDateAndTimeUtils.locatDateAndTime_5(timestamp);

        assertNotNull(result);
        assertTrue(result.contains("2025"));
    }

    @Test
    void testLocatDateAndTime_6_epochMillis() {
        long epoch = 1738061445000L; // fixed millis
        String result = LocalDateAndTimeUtils.locatDateAndTime_6(epoch);

        assertNotNull(result);
        assertTrue(result.contains("T"));
    }

    @Test
    void testLocatDateAndTime_7_epochMillisUTC() {
        long epoch = 1738061445000L;
        String result = LocalDateAndTimeUtils.locatDateAndTime_7(epoch);

        assertNotNull(result);
        assertTrue(result.endsWith("Z"));
    }

    @Test
    void testLocatDateAndTime_default() {
        String result = LocalDateAndTimeUtils.locatDateAndTime(sampleDateTime());
        assertEquals("2025-01-28 14:30:45", result);
    }

    @Test
    void testLocalDateAndTime_9_AMPM() {
        String timestamp = "2025-01-28T10:30:45+05:30";
        String result = LocalDateAndTimeUtils.localDateAndTime_9(timestamp);

        assertNotNull(result);
        assertTrue(result.contains("AM") || result.contains("PM"));
    }

    @Test
    void testLocalDateAndTime_8_UTC() {
        String timestamp = "2025-01-28T10:30:45+05:30";
        String result = LocalDateAndTimeUtils.localDateAndTime_8(timestamp);

        assertNotNull(result);
        assertTrue(result.contains("2025"));
    }

    @Test
    void testEpochEdgeCase() {
        long epochZero = 0L;
        String result = LocalDateAndTimeUtils.locatDateAndTime_6(epochZero);

        assertNotNull(result);
    }

    @Test
    void testInvalidOffsetTimestampThrows() {
        assertThrows(Exception.class, () ->
            LocalDateAndTimeUtils.localDateAndTime_9("INVALID_TIMESTAMP")
        );
    }

    @Test
    void testInvalidInstantThrows() {
        assertThrows(Exception.class, () ->
            LocalDateAndTimeUtils.locatDateAndTime_5("INVALID")
        );
    }
}
