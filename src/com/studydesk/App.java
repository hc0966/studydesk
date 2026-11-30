package com.studydesk;

import com.studydesk.db.Database;
import com.studydesk.db.FocusSessionDao;
import com.studydesk.db.TaskDao;
import com.studydesk.service.CsvExportService;
import com.studydesk.service.StatisticsService;
import com.studydesk.service.TaskService;
import com.studydesk.ui.MainFrame;
import com.studydesk.ui.UiUtils;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.Arrays;

/**
 * Application entry point.
 *
 * <p>Run with {@code --demo} to insert sample data on the first start. The
 * database is created automatically under {@code ./data/studydesk.db}.</p>
 */
public final class App {
    private App() {
    }

    public static void main(String[] args) {
        boolean demo = Arrays.asList(args).contains("--demo");
        SwingUtilities.invokeLater(() -> start(demo));
    }

    private static void start(boolean demo) {
        try {
            installLookAndFeel();
            UiUtils.installGlobalFonts();

            Database database = Database.forDefaultFile();
            database.initialize();

            TaskDao taskDao = new TaskDao(database);
            FocusSessionDao sessionDao = new FocusSessionDao(database);
            TaskService taskService = new TaskService(taskDao);
            StatisticsService statisticsService = new StatisticsService(taskDao, sessionDao);
            CsvExportService csvExportService = new CsvExportService();

            boolean demoSeeded = demo && DemoData.seed(taskService, taskDao, sessionDao);

            MainFrame frame = new MainFrame(
                    taskService, csvExportService, statisticsService, demoSeeded);
            frame.setVisible(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "StudyDesk 启动失败：\n" + ex.getMessage()
                            + "\n\n请确认 lib/ 目录中包含 sqlite-jdbc 依赖。",
                    "StudyDesk", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // The cross-platform look and feel remains a safe fallback.
        }
    }
}
