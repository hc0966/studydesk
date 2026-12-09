package studydesk;

import java.io.File;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口。
 * 第一次运行时自动创建空数据库，任务由用户自己添加。
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                start();
            }
        });
    }

    private static void start() {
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
}
