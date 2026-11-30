package com.studydesk.service;

import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExportServiceTest {
    @TempDir
    Path tempDir;

    private final CsvExportService service = new CsvExportService();

    @Test
    void escapesCommasQuotesAndLineBreaks() {
        assertEquals("plain", service.escape("plain"));
        assertEquals("\"a,b\"", service.escape("a,b"));
        assertEquals("\"a\"\"b\"", service.escape("a\"b"));
        assertEquals("\"line1\nline2\"", service.escape("line1\nline2"));
        assertEquals("", service.escape(null));
    }

    @Test
    void writesBomHeaderAndRfc4180Rows() throws Exception {
        Task task = new Task(7, "标题,逗号", "描述\"引号\"\n换行", "课程",
                Priority.HIGH, LocalDate.of(2026, 1, 2), TaskStatus.DONE,
                LocalDateTime.of(2026, 1, 1, 9, 0),
                LocalDateTime.of(2026, 1, 2, 10, 0));
        Path file = tempDir.resolve("nested/tasks.csv");
        service.writeCsv(List.of(task), file);

        String content = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(content.startsWith("\uFEFFID,标题"));
        assertTrue(content.contains("\"标题,逗号\""));
        assertTrue(content.contains("\"描述\"\"引号\"\"\n换行\""));
        assertTrue(content.contains("2026-01-02"));
        assertTrue(content.contains("高"));
        assertTrue(content.contains("已完成"));
    }

    @Test
    void exportCreatesTimestampedFile() throws Exception {
        Task task = new Task("任务", "", "课程", Priority.LOW, null);
        Path file = service.exportTasks(List.of(task), tempDir.resolve("exports"));
        assertTrue(Files.exists(file));
        assertTrue(file.getFileName().toString().startsWith("tasks-"));
        assertTrue(file.getFileName().toString().endsWith(".csv"));
    }
}
