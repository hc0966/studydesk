package com.studydesk.service;

import com.studydesk.db.Database;
import com.studydesk.db.TaskDao;
import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {
    @TempDir
    Path tempDir;

    private TaskService service;

    @BeforeEach
    void setUp() {
        Database database = Database.forFile(tempDir.resolve("tasks.db"));
        database.initialize();
        service = new TaskService(new TaskDao(database));
    }

    @Test
    void addTrimsFieldsAndAssignsDefaults() {
        Task saved = service.add(new Task("  复习 Java  ", "  集合框架  ", " ",
                Priority.HIGH, LocalDate.now().plusDays(1)));
        assertTrue(saved.getId() > 0);
        assertEquals("复习 Java", saved.getTitle());
        assertEquals("集合框架", saved.getDescription());
        assertEquals("未分类", saved.getCategory());
        assertEquals(TaskStatus.TODO, saved.getStatus());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void addRejectsBlankTitle() {
        Task invalid = new Task("   ", "", "课程", Priority.LOW, null);
        assertThrows(IllegalArgumentException.class, () -> service.add(invalid));
    }

    @Test
    void toggleDoneSetsAndClearsCompletionTime() {
        Task task = service.add(new Task("任务", "", "课程", Priority.MEDIUM, null));
        service.toggleDone(task.getId());
        Task done = service.findById(task.getId());
        assertEquals(TaskStatus.DONE, done.getStatus());
        assertNotNull(done.getCompletedAt());

        service.toggleDone(task.getId());
        Task reopened = service.findById(task.getId());
        assertEquals(TaskStatus.TODO, reopened.getStatus());
        assertNull(reopened.getCompletedAt());
    }

    @Test
    void filterSearchesTextAndAppliesStatusAndPriority() {
        Task java = service.add(new Task("Java 集合", "List 与 Map", "课程",
                Priority.HIGH, null));
        service.add(new Task("数据库复习", "SQL 查询", "课程", Priority.LOW, null));
        service.add(new Task("跑步", "操场三公里", "生活", Priority.MEDIUM, null));

        List<Task> all = service.getAll();
        assertEquals(3, all.size());
        assertEquals(1, service.filter(all, "sql", null, null).size());
        assertEquals(1, service.filter(all, "生活", null, null).size());
        assertEquals(1, service.filter(all, "", null, Priority.HIGH).size());
        assertEquals(3, service.filter(all, "", null, null).size());

        service.toggleDone(java.getId());
        List<Task> todo = service.filter(service.getAll(), "", TaskStatus.TODO, null);
        assertEquals(2, todo.size());
    }

    @Test
    void categoriesAreDistinct() {
        service.add(new Task("A", "", "课程", Priority.LOW, null));
        service.add(new Task("B", "", "课程", Priority.LOW, null));
        service.add(new Task("C", "", "阅读", Priority.LOW, null));
        List<String> categories = service.categories();
        assertEquals(2, categories.size());
        assertTrue(categories.contains("课程"));
        assertTrue(categories.contains("阅读"));
    }

    @Test
    void countsAndCompletionRate() {
        Task first = service.add(new Task("A", "", "课程", Priority.LOW, null));
        service.add(new Task("B", "", "课程", Priority.LOW, null));
        service.toggleDone(first.getId());

        assertEquals(2, service.countAll());
        assertEquals(1, service.countDone());
        assertEquals(50.0, service.completionRate(), 0.001);
    }
}
