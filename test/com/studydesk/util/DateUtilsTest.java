package com.studydesk.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateUtilsTest {
    @Test
    void formatsAndParsesDates() {
        LocalDate date = LocalDate.of(2026, 2, 3);
        assertEquals("2026-02-03", DateUtils.formatDate(date));
        assertEquals(date, DateUtils.parseDate(" 2026-02-03 "));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate(null));
        assertEquals("", DateUtils.formatDate(null));
    }

    @Test
    void parsesBothStoredDateTimeFormats() {
        LocalDateTime expected = LocalDateTime.of(2026, 2, 3, 4, 5, 6);
        assertEquals(expected, DateUtils.parseDateTime("2026-02-03 04:05:06"));
        assertEquals(expected, DateUtils.parseDateTime("2026-02-03T04:05:06"));
        assertEquals("2026-02-03 04:05:06", DateUtils.formatDateTime(expected));
        assertNull(DateUtils.parseDateTime(null));
    }

    @Test
    void rejectsInvalidDate() {
        assertThrows(DateTimeParseException.class, () -> DateUtils.parseDate("2026/02/03"));
    }

    @Test
    void formatsClockAndDuration() {
        assertEquals("00:00", DateUtils.formatClock(0));
        assertEquals("01:05", DateUtils.formatClock(65));
        assertEquals("00:00", DateUtils.formatClock(-10));
        assertEquals("0 分钟", DateUtils.formatDuration(0));
        assertEquals("45 分钟", DateUtils.formatDuration(45));
        assertEquals("1 小时", DateUtils.formatDuration(60));
        assertEquals("2 小时 5 分钟", DateUtils.formatDuration(125));
    }

    @Test
    void extractsDateFromTimestamp() {
        assertEquals(LocalDate.of(2026, 2, 3),
                DateUtils.dateOf("2026-02-03 04:05:06"));
        assertNull(DateUtils.dateOf("short"));
        assertNull(DateUtils.dateOf(null));
    }
}
