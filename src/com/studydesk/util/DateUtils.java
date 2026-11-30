package com.studydesk.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Centralised date/time formats. Keeping them in one place avoids the classic
 * "works in one screen, breaks in another" bug in Swing applications.
 */
public final class DateUtils {
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter ISO_FORMAT =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private DateUtils() {
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME_FORMAT.format(dateTime);
    }

    /**
     * Parses a user-entered date. Blank input means "no due date".
     *
     * @throws DateTimeParseException when the text is not yyyy-MM-dd
     */
    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), DATE_FORMAT);
    }

    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String value = text.trim();
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            return LocalDateTime.parse(value, ISO_FORMAT);
        }
    }

    /**
     * Formats a number of seconds as mm:ss for the Pomodoro display.
     */
    public static String formatClock(int totalSeconds) {
        int safe = Math.max(0, totalSeconds);
        int minutes = safe / 60;
        int seconds = safe % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Human-readable duration used in labels and exported reports.
     */
    public static String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + " 分钟";
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        return rest == 0 ? hours + " 小时" : hours + " 小时 " + rest + " 分钟";
    }

    /**
     * Extracts the date part from an ISO-like database timestamp.
     */
    public static LocalDate dateOf(String dateTimeText) {
        if (dateTimeText == null || dateTimeText.length() < 10) {
            return null;
        }
        return LocalDate.parse(dateTimeText.substring(0, 10), DATE_FORMAT);
    }
}
