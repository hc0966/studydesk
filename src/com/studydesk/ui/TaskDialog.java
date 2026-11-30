package com.studydesk.ui;

import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;
import com.studydesk.util.DateUtils;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Modal form for creating and editing a task. The dialog validates input and
 * returns a fully populated {@link Task}; persistence is the caller's job.
 */
public class TaskDialog extends JDialog {
    private final Task editingTask;
    private final JTextField titleField = new JTextField(28);
    private final JTextArea descriptionArea = new JTextArea(4, 28);
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JComboBox<TaskStatus> statusBox = new JComboBox<>(TaskStatus.values());
    private final JTextField dueDateField = new JTextField(14);
    private JComboBox<String> categoryBox;
    private Task result;

    public TaskDialog(Window owner, Task task, List<String> existingCategories) {
        super(owner, task == null ? "新建学习任务" : "编辑学习任务",
                ModalityType.APPLICATION_MODAL);
        this.editingTask = task;
        buildUi(existingCategories);
        if (task != null) {
            fill(task);
        } else {
            statusBox.setSelectedItem(TaskStatus.TODO);
            statusBox.setEnabled(false);
            statusBox.setToolTipText("新建任务默认为待完成，可在列表中标记完成");
        }
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void buildUi(List<String> existingCategories) {
        Set<String> categories = new LinkedHashSet<>();
        categories.add("学习");
        categories.add("课程");
        categories.add("考试");
        categories.add("生活");
        categories.add("其他");
        if (existingCategories != null) {
            categories.addAll(existingCategories);
        }
        categoryBox = new JComboBox<>(categories.toArray(new String[0]));
        categoryBox.setEditable(true);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 8, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addRow(form, gbc, row++, "标题 *", titleField);
        addRow(form, gbc, row++, "描述", new JScrollPane(descriptionArea));
        addRow(form, gbc, row++, "分类", categoryBox);
        addRow(form, gbc, row++, "优先级", priorityBox);
        addRow(form, gbc, row++, "截止日期", dueDateField);
        gbc.gridx = 1;
        gbc.gridy = row++;
        JLabel dateHint = new JLabel("格式：yyyy-MM-dd，可留空");
        dateHint.setFont(UiUtils.FONT_SMALL);
        dateHint.setForeground(UiUtils.MUTED);
        form.add(dateHint, gbc);
        addRow(form, gbc, row, "状态", statusBox);

        JButton cancelButton = UiUtils.button("取消");
        cancelButton.addActionListener(event -> dispose());
        JButton saveButton = UiUtils.button("保存");
        saveButton.addActionListener(event -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 18, 16, 18));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        JPanel content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        descriptionArea.setPreferredSize(new Dimension(320, 90));
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row,
                        String labelText, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(UiUtils.FONT_BOLD);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        form.add(field, gbc);
    }

    private void fill(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        categoryBox.setSelectedItem(task.getCategory());
        priorityBox.setSelectedItem(task.getPriority());
        statusBox.setSelectedItem(task.getStatus());
        dueDateField.setText(DateUtils.formatDate(task.getDueDate()));
    }

    private void save() {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        if (title.isEmpty()) {
            UiUtils.showError(this, "请填写任务标题。");
            titleField.requestFocusInWindow();
            return;
        }

        LocalDate dueDate;
        try {
            dueDate = DateUtils.parseDate(dueDateField.getText());
        } catch (DateTimeParseException ex) {
            UiUtils.showError(this, "截止日期格式不正确，请使用 yyyy-MM-dd，例如 2026-12-31。");
            dueDateField.requestFocusInWindow();
            return;
        }

        String category = String.valueOf(categoryBox.getSelectedItem()).trim();
        if (category.isEmpty() || "null".equals(category)) {
            category = "未分类";
        }
        Priority priority = (Priority) priorityBox.getSelectedItem();
        TaskStatus status = (TaskStatus) statusBox.getSelectedItem();

        Task task = editingTask == null
                ? new Task(title, descriptionArea.getText(), category, priority, dueDate)
                : editingTask;
        task.setTitle(title);
        task.setDescription(descriptionArea.getText());
        task.setCategory(category);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setStatus(status);
        if (status == TaskStatus.DONE) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }
        } else {
            task.setCompletedAt(null);
        }

        result = task;
        dispose();
    }

    /**
     * Shows the dialog and returns the edited task, or null when cancelled.
     */
    public Task showDialog() {
        setVisible(true);
        return result;
    }
}
