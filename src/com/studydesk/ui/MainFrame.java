package com.studydesk.ui;

import com.studydesk.service.CsvExportService;
import com.studydesk.service.StatisticsService;
import com.studydesk.service.TaskService;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/**
 * Main window. The three tabs are deliberately independent so that each panel
 * can be understood and tested on its own.
 */
public class MainFrame extends JFrame {
    private final TaskService taskService;
    private final CsvExportService csvExportService;
    private final StatisticsService statisticsService;

    private final TaskPanel taskPanel;
    private final TimerPanel timerPanel;
    private final StatsPanel statsPanel;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusLabel = new JLabel(" ");
    private final boolean demoMode;

    public MainFrame(TaskService taskService, CsvExportService csvExportService,
                     StatisticsService statisticsService, boolean demoMode) {
        super("StudyDesk - 个人学习任务与番茄钟");
        this.taskService = taskService;
        this.csvExportService = csvExportService;
        this.statisticsService = statisticsService;
        this.demoMode = demoMode;

        statsPanel = new StatsPanel(statisticsService);
        timerPanel = new TimerPanel(taskService, statisticsService, this::refreshStatistics);
        taskPanel = new TaskPanel(taskService, csvExportService, this::refreshAll);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1140, 780);
        setLocationRelativeTo(null);
        setJMenuBar(createMenuBar());
        setLayout(new BorderLayout());
        add(createTabs(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        if (demoMode) {
            setTitle(getTitle() + "（示例数据）");
        }
        refreshAll();
    }

    private JTabbedPane createTabs() {
        tabs.addTab("任务", taskPanel);
        tabs.addTab("专注", timerPanel);
        tabs.addTab("统计", statsPanel);
        tabs.addChangeListener(event -> refreshCurrentTab());
        return tabs;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiUtils.BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        statusLabel.setFont(UiUtils.FONT_SMALL);
        statusLabel.setForeground(UiUtils.MUTED);

        JLabel storageLabel = new JLabel("本地 SQLite · 无需联网", SwingConstants.RIGHT);
        storageLabel.setFont(UiUtils.FONT_SMALL);
        storageLabel.setForeground(UiUtils.MUTED);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(storageLabel, BorderLayout.EAST);
        return bar;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("文件");
        JMenuItem exportItem = new JMenuItem("导出任务 CSV...");
        exportItem.setAccelerator(KeyStroke.getKeyStroke(
                KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK));
        exportItem.addActionListener(event -> taskPanel.exportCsv());
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(event -> dispose());
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("帮助");
        JMenuItem usageItem = new JMenuItem("使用说明");
        usageItem.addActionListener(event -> showUsage());
        helpMenu.add(usageItem);
        JMenuItem aboutItem = new JMenuItem("关于 StudyDesk");
        aboutItem.addActionListener(event -> showAbout());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void refreshCurrentTab() {
        int index = tabs.getSelectedIndex();
        if (index == 0) {
            taskPanel.loadData();
        } else if (index == 1) {
            timerPanel.reloadTasks();
            timerPanel.refreshSummary();
        } else {
            statsPanel.refresh();
        }
        updateStatus();
    }

    /**
     * Called after a task changes; refreshes the list, the task combo and the
     * dashboard so the three tabs never show stale numbers.
     */
    private void refreshAll() {
        taskPanel.loadData();
        timerPanel.reloadTasks();
        statsPanel.refresh();
        updateStatus();
    }

    private void refreshStatistics() {
        statsPanel.refresh();
        timerPanel.refreshSummary();
        updateStatus();
    }

    private void updateStatus() {
        try {
            statusLabel.setText("共 " + taskService.countAll() + " 个任务，已完成 "
                    + taskService.countDone() + " 个 · 数据文件 ./data/studydesk.db");
        } catch (RuntimeException ex) {
            statusLabel.setText("数据库状态不可用");
        }
    }

    private void showUsage() {
        String message = """
                1. 在「任务」页新建任务，设置分类、优先级和截止日期。
                2. 选中任务后可以编辑、删除、标记完成，或导出为 CSV。
                3. 在「专注」页选择关联任务，点击「开始专注」运行番茄钟。
                4. 专注结束后，本次时长会自动写入统计。
                5. 在「统计」页查看最近 7 天的专注与完成情况。

                所有数据保存在本机 ./data/studydesk.db，不需要网络。
                """;
        JOptionPane.showMessageDialog(this, message, "使用说明",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAbout() {
        String message = """
                StudyDesk 1.0
                个人学习任务与番茄钟管理器

                技术：Java 17、Swing、SQLite JDBC
                课程：Java 程序设计期末项目

                本项目为个人独立完成的课程作业。
                第三方库及版权信息见 README 与 docs/REFERENCES.md。
                """;
        JOptionPane.showMessageDialog(this, message, "关于 StudyDesk",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
