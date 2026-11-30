package com.studydesk.ui;

import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;
import com.studydesk.service.CsvExportService;
import com.studydesk.service.TaskService;
import com.studydesk.util.DateUtils;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * The main task list: filtering, CRUD, completion toggle and CSV export.
 */
public class TaskPanel extends JPanel {
    private static final String ALL_STATUS = "全部状态";
    private static final String ALL_PRIORITY = "全部优先级";

    private final TaskService taskService;
    private final CsvExportService csvExportService;
    private final Runnable onDataChanged;

    private final TaskTableModel tableModel = new TaskTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{ALL_STATUS, "待完成", "已完成"});
    private final JComboBox<String> priorityFilter =
            new JComboBox<>(new String[]{ALL_PRIORITY, "高", "中", "低"});
    private final JLabel countLabel = new JLabel(" ");
    private final JButton editButton = UiUtils.button("编辑");
    private final JButton deleteButton = UiUtils.button("删除");
    private final JButton toggleButton = UiUtils.button("标记完成");

    private List<Task> allTasks = new ArrayList<>();

    public TaskPanel(TaskService taskService, CsvExportService csvExportService,
                     Runnable onDataChanged) {
        this.taskService = taskService;
        this.csvExportService = csvExportService;
        this.onDataChanged = onDataChanged;
        buildUi();
        loadData();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = UiUtils.label("学习任务", UiUtils.FONT_TITLE);
        JLabel subtitle = UiUtils.label(
                "管理课程任务、截止日期与完成状态；双击一行可以编辑。",
                UiUtils.FONT_SMALL);
        subtitle.setForeground(UiUtils.MUTED);
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(new JLabel("搜索"));
        searchField.setPreferredSize(new Dimension(210, 28));
        searchField.setToolTipText("搜索标题、描述或分类");
        filters.add(searchField);
        filters.add(statusFilter);
        filters.add(priorityFilter);
        JButton refreshButton = UiUtils.button("刷新");
        refreshButton.addActionListener(event -> loadData());
        filters.add(refreshButton);

        JButton addButton = UiUtils.button("新建任务");
        addButton.addActionListener(event -> addTask());
        editButton.addActionListener(event -> editTask());
        deleteButton.addActionListener(event -> deleteTask());
        toggleButton.addActionListener(event -> toggleDone());
        JButton exportButton = UiUtils.button("导出 CSV");
        exportButton.addActionListener(event -> exportCsv());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(toggleButton);
        toolbar.add(exportButton);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.add(header, BorderLayout.NORTH);
        north.add(filters, BorderLayout.CENTER);
        north.add(toolbar, BorderLayout.SOUTH);

        UiUtils.tuneTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new TaskCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(48);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(85);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiUtils.BORDER));

        countLabel.setFont(UiUtils.FONT_SMALL);
        countLabel.setForeground(UiUtils.MUTED);
        JPanel south = new JPanel(new BorderLayout());
        south.add(countLabel, BorderLayout.WEST);

        add(north, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilter();
            }
        });
        statusFilter.addActionListener(event -> applyFilter());
        priorityFilter.addActionListener(event -> applyFilter());
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editTask();
                }
            }
        });
    }

    public void loadData() {
        try {
            allTasks = taskService.getAll();
            applyFilter();
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "读取任务失败：" + ex.getMessage());
        }
    }

    private void applyFilter() {
        TaskStatus status = null;
        int statusIndex = statusFilter.getSelectedIndex();
        if (statusIndex == 1) {
            status = TaskStatus.TODO;
        } else if (statusIndex == 2) {
            status = TaskStatus.DONE;
        }

        Priority priority = null;
        int priorityIndex = priorityFilter.getSelectedIndex();
        if (priorityIndex == 1) {
            priority = Priority.HIGH;
        } else if (priorityIndex == 2) {
            priority = Priority.MEDIUM;
        } else if (priorityIndex == 3) {
            priority = Priority.LOW;
        }

        List<Task> filtered = taskService.filter(
                allTasks, searchField.getText(), status, priority);
        tableModel.setTasks(filtered);
        countLabel.setText("共 " + allTasks.size() + " 个任务，当前显示 "
                + filtered.size() + " 个");
        updateButtons();
    }

    private void updateButtons() {
        Task selected = selectedTask();
        boolean hasSelection = selected != null;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        toggleButton.setEnabled(hasSelection);
        toggleButton.setText(hasSelection && selected.isDone() ? "恢复待办" : "标记完成");
    }

    private Task selectedTask() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getTaskAt(modelRow);
    }

    private void addTask() {
        TaskDialog dialog = new TaskDialog(
                SwingUtilities.getWindowAncestor(this), null, taskService.categories());
        Task task = dialog.showDialog();
        if (task == null) {
            return;
        }
        try {
            taskService.add(task);
            loadData();
            fireDataChanged();
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "新建任务失败：" + ex.getMessage());
        }
    }

    private void editTask() {
        Task selected = selectedTask();
        if (selected == null) {
            return;
        }
        TaskDialog dialog = new TaskDialog(
                SwingUtilities.getWindowAncestor(this), selected, taskService.categories());
        Task edited = dialog.showDialog();
        if (edited == null) {
            return;
        }
        try {
            taskService.update(edited);
            loadData();
            fireDataChanged();
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "保存任务失败：" + ex.getMessage());
        }
    }

    private void deleteTask() {
        Task selected = selectedTask();
        if (selected == null) {
            return;
        }
        if (!UiUtils.confirm(this, "确定删除任务「" + selected.getTitle() + "」吗？")) {
            return;
        }
        try {
            taskService.delete(selected.getId());
            loadData();
            fireDataChanged();
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "删除任务失败：" + ex.getMessage());
        }
    }

    private void toggleDone() {
        Task selected = selectedTask();
        if (selected == null) {
            return;
        }
        try {
            taskService.toggleDone(selected.getId());
            loadData();
            fireDataChanged();
        } catch (RuntimeException ex) {
            UiUtils.showError(this, "更新任务状态失败：" + ex.getMessage());
        }
    }

    /**
     * Exports every task (not just the filtered view) to ./exports.
     */
    public void exportCsv() {
        try {
            Path file = csvExportService.exportTasks(allTasks, Paths.get("exports"));
            UiUtils.showInfo(this,
                    "已导出 " + allTasks.size() + " 个任务到：\n" + file.toAbsolutePath(),
                    "导出完成");
        } catch (IOException ex) {
            UiUtils.showError(this, "导出 CSV 失败：" + ex.getMessage());
        }
    }

    private void fireDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private static class TaskTableModel extends AbstractTableModel {
        private static final String[] COLUMNS =
                {"ID", "标题", "分类", "优先级", "截止日期", "状态"};
        private List<Task> tasks = new ArrayList<>();

        void setTasks(List<Task> tasks) {
            this.tasks = tasks == null ? new ArrayList<>() : new ArrayList<>(tasks);
            fireTableDataChanged();
        }

        Task getTaskAt(int row) {
            if (row < 0 || row >= tasks.size()) {
                return null;
            }
            return tasks.get(row);
        }

        @Override
        public int getRowCount() {
            return tasks.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 0 ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Task task = tasks.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return task.getId();
                case 1:
                    return task.getTitle();
                case 2:
                    return task.getCategory();
                case 3:
                    return task.getPriority().getLabel();
                case 4:
                    return task.getDueDate() == null
                            ? "—" : DateUtils.formatDate(task.getDueDate());
                case 5:
                    return task.getStatus().getLabel();
                default:
                    return "";
            }
        }
    }

    private class TaskCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            Task task = tableModel.getTaskAt(table.convertRowIndexToModel(row));
            if (component instanceof JLabel label) {
                label.setToolTipText(UiUtils.taskTooltip(task));
                if (!isSelected) {
                    if (task != null && task.isDone()) {
                        label.setForeground(new Color(128, 128, 128));
                    } else if (task != null && task.isOverdue()) {
                        label.setForeground(UiUtils.DANGER);
                    } else {
                        label.setForeground(table.getForeground());
                    }
                }
            }
            return component;
        }
    }
}
