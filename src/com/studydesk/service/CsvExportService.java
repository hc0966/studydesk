package com.studydesk.service;

import com.studydesk.model.Task;
import com.studydesk.util.DateUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Writes task data as RFC 4180-style CSV. A UTF-8 BOM is included so that
 * Excel on Windows detects the encoding correctly.
 */
public class CsvExportService {
    private static final DateTimeFormatter FILE_STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final String HEADER =
            "ID,标题,描述,分类,优先级,截止日期,状态,创建时间,完成时间";

    /**
     * Exports to {@code directory/tasks-yyyyMMdd-HHmmss.csv} and returns the
     * created file.
     */
    public Path exportTasks(List<Task> tasks, Path directory) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve("tasks-" + FILE_STAMP.format(LocalDateTime.now()) + ".csv");
        writeCsv(tasks, file);
        return file;
    }

    /**
     * Writes to an explicit file (used by tests and by the UI when a custom
     * destination is added later).
     */
    public void writeCsv(List<Task> tasks, Path file) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append(HEADER).append("\r\n");
        for (Task task : tasks) {
            csv.append(task.getId()).append(',')
                    .append(escape(task.getTitle())).append(',')
                    .append(escape(task.getDescription())).append(',')
                    .append(escape(task.getCategory())).append(',')
                    .append(escape(task.getPriority().getLabel())).append(',')
                    .append(escape(DateUtils.formatDate(task.getDueDate()))).append(',')
                    .append(escape(task.getStatus().getLabel())).append(',')
                    .append(escape(DateUtils.formatDateTime(task.getCreatedAt()))).append(',')
                    .append(escape(DateUtils.formatDateTime(task.getCompletedAt())))
                    .append("\r\n");
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, csv.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Quotes a field when it contains a comma, quote or line break.
     */
    String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
