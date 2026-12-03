package studydesk;

import java.io.File;
import java.util.ArrayList;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口。
 * 运行参数加 --demo 时，如果数据库是空的，会添加几条示例任务。
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                start(args);
            }
        });
    }

    private static void start(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // 如果 Nimbus 不可用，就继续使用系统默认外观。
        }

        try {
            File dataDirectory = new File("data");
            if (!dataDirectory.exists()) {
                dataDirectory.mkdirs();
            }

            TaskStore store = new TaskStore("data/studydesk.db");
            if (args.length > 0 && args[0].equals("--demo") && store.findAll().isEmpty()) {
                addDemoData(store);
            }

            MainFrame frame = new MainFrame(store);
            frame.setVisible(true);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "程序启动失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static void addDemoData(TaskStore store) {
        ArrayList<Task> tasks = new ArrayList<Task>();
        tasks.add(new Task(0, "复习 Java 集合框架", "课程学习", "高", "2026-12-01", false));
        tasks.add(new Task(0, "完成 Week11 Swing 练习", "课程作业", "高", "2026-12-02", true));
        tasks.add(new Task(0, "阅读《Effective Java》第 3 章", "阅读", "中", "2026-12-05", false));
        tasks.add(new Task(0, "整理 JDBC 笔记", "课程学习", "中", "2026-11-29", true));
        tasks.add(new Task(0, "准备期末考试", "考试", "高", "2026-12-14", false));
        tasks.add(new Task(0, "整理本周课堂笔记", "课程学习", "低", "2026-12-03", true));

        for (int i = 0; i < tasks.size(); i++) {
            store.add(tasks.get(i));
        }
    }
}
