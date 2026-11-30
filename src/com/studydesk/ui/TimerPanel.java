package com.studydesk.ui;

import com.studydesk.model.Task;
import com.studydesk.service.FocusTimerService;
import com.studydesk.service.StatisticsService;
import com.studydesk.service.TaskService;
import com.studydesk.util.DateUtils;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Pomodoro tab: a configurable focus/break countdown, an optional task link and
 * a small summary of today's activity.
 */
public class TimerPanel extends JPanel {
    private final TaskService taskService;
    private final StatisticsService statisticsService;
    private final Runnable onDataChanged;
    private final FocusTimerService timer;

    private final JLabel modeLabel = new JLabel("准备专注", SwingConstants.CENTER);
    private final JLabel clockLabel = new JLabel("25:00", SwingConstants.CENTER);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JComboBox<TaskItem> taskBox = new JComboBox<>();
    private final JSpinner focusSpinner =
            new JSpinner(new SpinnerNumberModel(25, 1, 90, 1));
    private final JSpinner breakSpinner =
            new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
    private final JCheckBox autoBreakBox = new JCheckBox("专注结束后自动开始休息", true);
    private final JButton primaryButton = UiUtils.button("开始专注");
    private final JButton resetButton = UiUtils.button("重置");
    private final JLabel todayFocusLabel = new JLabel(" ");
    private final JLabel todayDoneLabel = new JLabel(" ");

    public TimerPanel(TaskService taskService, StatisticsService statisticsService,
                      Runnable onDataChanged) {
        this.taskService = taskService;
        this.statisticsService = statisticsService;
        this.onDataChanged = onDataChanged;
        this.timer = new FocusTimerService(new FocusTimerService.Listener() {
            @Override
            public void onTick(int remainingSeconds) {
                SwingUtilities.invokeLater(() -> {
                    clockLabel.setText(DateUtils.formatClock(remainingSeconds));
                    progressBar.setValue((int) Math.round(timer.getProgress() * 100));
                });
            }

            @Override
            public void onStateChanged(FocusTimerService.State state) {
                SwingUtilities.invokeLater(TimerPanel.this::updateControls);
            }

            @Override
            public void onFinished(FocusTimerService.Mode mode, int plannedMinutes) {
                SwingUtilities.invokeLater(() -> handleFinished(mode, plannedMinutes));
            }
        });
        buildUi();
        reloadTasks();
        refreshSummary();
        updateControls();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = UiUtils.label("番茄专注", UiUtils.FONT_TITLE);
        JLabel subtitle = UiUtils.label(
                "25 分钟专注 + 5 分钟休息；计时结束后会自动保存本次专注记录。",
                UiUtils.FONT_SMALL);
        subtitle.setForeground(UiUtils.MUTED);
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        modeLabel.setFont(UiUtils.FONT_SECTION);
        modeLabel.setForeground(UiUtils.MUTED);
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        clockLabel.setFont(UiUtils.FONT_CLOCK);
        clockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressBar.setStringPainted(false);

        taskBox.setPreferredSize(new Dimension(300, 28));
        JPanel taskRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        taskRow.add(new JLabel("关联任务"));
        taskRow.add(taskBox);

        focusSpinner.setPreferredSize(new Dimension(64, 28));
        breakSpinner.setPreferredSize(new Dimension(64, 28));
        JPanel durationRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        durationRow.add(new JLabel("专注"));
        durationRow.add(focusSpinner);
        durationRow.add(new JLabel("分钟"));
        durationRow.add(Box.createHorizontalStrut(18));
        durationRow.add(new JLabel("休息"));
        durationRow.add(breakSpinner);
        durationRow.add(new JLabel("分钟"));

        autoBreakBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        primaryButton.setPreferredSize(new Dimension(130, 36));
        primaryButton.addActionListener(event -> toggleTimer());
        resetButton.setPreferredSize(new Dimension(90, 36));
        resetButton.addActionListener(event -> resetTimer());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonRow.add(primaryButton);
        buttonRow.add(resetButton);

        JPanel tips = new JPanel(new BorderLayout(0, 4));
        tips.setOpaque(false);
        tips.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiUtils.BORDER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));
        tips.setAlignmentX(Component.CENTER_ALIGNMENT);
        tips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        JLabel tipTitle = UiUtils.label("使用流程", UiUtils.FONT_BOLD);
        JLabel tipText = new JLabel("<html>① 在「任务」页创建任务　② 选择关联任务与专注时长<br>"
                + "③ 点击「开始专注」，结束后自动记录本次专注</html>");
        tipText.setFont(UiUtils.FONT_SMALL);
        tipText.setForeground(UiUtils.MUTED);
        tips.add(tipTitle, BorderLayout.NORTH);
        tips.add(tipText, BorderLayout.CENTER);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UiUtils.cardBorder());
        card.add(modeLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(clockLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(20));
        card.add(taskRow);
        card.add(Box.createVerticalStrut(10));
        card.add(durationRow);
        card.add(Box.createVerticalStrut(10));
        card.add(autoBreakBox);
        card.add(Box.createVerticalStrut(20));
        card.add(buttonRow);
        card.add(Box.createVerticalGlue());
        card.add(tips);

        todayFocusLabel.setFont(UiUtils.FONT_SMALL);
        todayDoneLabel.setFont(UiUtils.FONT_SMALL);
        todayFocusLabel.setForeground(UiUtils.MUTED);
        todayDoneLabel.setForeground(UiUtils.MUTED);
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        summary.add(todayFocusLabel);
        summary.add(todayDoneLabel);

        add(header, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
    }

    private void toggleTimer() {
        FocusTimerService.State state = timer.getState();
        if (state == FocusTimerService.State.RUNNING) {
            timer.pause();
            return;
        }
        if (state == FocusTimerService.State.PAUSED) {
            timer.resume();
            return;
        }
        int minutes = (Integer) focusSpinner.getValue();
        progressBar.setValue(0);
        clockLabel.setText(DateUtils.formatClock(minutes * 60));
        timer.start(FocusTimerService.Mode.FOCUS, minutes);
    }

    private void resetTimer() {
        timer.reset();
        int minutes = (Integer) focusSpinner.getValue();
        clockLabel.setText(DateUtils.formatClock(minutes * 60));
        progressBar.setValue(0);
        modeLabel.setText("准备专注");
        updateControls();
    }

    private void updateControls() {
        FocusTimerService.State state = timer.getState();
        boolean running = state == FocusTimerService.State.RUNNING;
        boolean paused = state == FocusTimerService.State.PAUSED;
        boolean idle = state == FocusTimerService.State.IDLE;

        if (running) {
            primaryButton.setText("暂停");
            modeLabel.setText(timer.getMode() == FocusTimerService.Mode.FOCUS
                    ? "专注中" : "休息中");
        } else if (paused) {
            primaryButton.setText("继续");
            modeLabel.setText("已暂停");
        } else {
            primaryButton.setText("开始专注");
            if (modeLabel.getText().isEmpty()) {
                modeLabel.setText("准备专注");
            }
        }

        resetButton.setEnabled(!idle);
        focusSpinner.setEnabled(idle);
        breakSpinner.setEnabled(idle);
        taskBox.setEnabled(idle);
        autoBreakBox.setEnabled(idle);
    }

    /**
     * Called after a focus session has ended. The callback already runs on the
     * Swing event dispatch thread.
     */
    private void handleFinished(FocusTimerService.Mode mode, int minutes) {
        if (mode == FocusTimerService.Mode.FOCUS) {
            try {
                statisticsService.recordFocusSession(selectedTaskId(), minutes);
            } catch (RuntimeException ex) {
                UiUtils.showError(this, "保存专注记录失败：" + ex.getMessage());
            }
            refreshSummary();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            clockLabel.setText("00:00");
            progressBar.setValue(100);
            UiUtils.showInfo(this, "专注完成！本次记录了 " + minutes + " 分钟。", "番茄钟");
            if (autoBreakBox.isSelected()) {
                int breakMinutes = (Integer) breakSpinner.getValue();
                timer.start(FocusTimerService.Mode.BREAK, breakMinutes);
            } else {
                modeLabel.setText("专注完成");
                primaryButton.setText("开始专注");
                resetButton.setEnabled(true);
            }
        } else {
            UiUtils.showInfo(this, "休息结束，准备开始下一轮专注。", "番茄钟");
            int focusMinutes = (Integer) focusSpinner.getValue();
            clockLabel.setText(DateUtils.formatClock(focusMinutes * 60));
            progressBar.setValue(0);
            modeLabel.setText("准备专注");
            updateControls();
        }
    }

    public void reloadTasks() {
        Integer previous = selectedTaskId();
        taskBox.removeAllItems();
        taskBox.addItem(new TaskItem(null, "不关联任务"));
        try {
            for (Task task : taskService.getAll()) {
                if (!task.isDone()) {
                    taskBox.addItem(new TaskItem(task.getId(), task.getTitle()));
                }
            }
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "读取任务列表失败：" + ex.getMessage());
        }
        if (previous != null) {
            for (int i = 0; i < taskBox.getItemCount(); i++) {
                TaskItem item = taskBox.getItemAt(i);
                if (previous.equals(item.id)) {
                    taskBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    public void refreshSummary() {
        try {
            todayFocusLabel.setText("今日专注："
                    + DateUtils.formatDuration(statisticsService.todayFocusMinutes()));
            todayDoneLabel.setText("今日完成："
                    + statisticsService.todayCompleted() + " 个任务");
        } catch (RuntimeException ex) {
            todayFocusLabel.setText("今日专注：—");
            todayDoneLabel.setText("今日完成：—");
        }
    }

    private Integer selectedTaskId() {
        Object selected = taskBox.getSelectedItem();
        return selected instanceof TaskItem ? ((TaskItem) selected).id : null;
    }

    /**
     * A combo-box item that keeps the database id while showing the title.
     */
    private static class TaskItem {
        private final Integer id;
        private final String title;

        private TaskItem(Integer id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
