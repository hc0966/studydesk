package studydesk;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * 主窗口：上面是任务列表，下面是番茄钟。
 */
public class MainFrame extends JFrame {

    private final TaskStore store;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PomodoroPanel pomodoroPanel;

    private final JTextField titleField = new JTextField(14);
    private final JTextField categoryField = new JTextField(8);
    private final JTextField dueField = new JTextField(9);
    private final JComboBox<String> priorityBox =
            new JComboBox<String>(new String[]{"高", "中", "低"});
    private final JLabel statusLabel = new JLabel(" ");

    private int selectedId = -1;
    private boolean selectedDone = false;

    public MainFrame(TaskStore store) {
        super("StudyDesk - 学习任务与番茄钟");
        this.store = store;
        this.pomodoroPanel = new PomodoroPanel();

        tableModel = new DefaultTableModel(
                new String[]{"ID", "标题", "分类", "优先级", "截止日期", "状态"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Microsoft YaHei UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        buildInterface();
        loadTasks();

        setSize(980, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                pomodoroPanel.stopTimer();
                dispose();
            }
        });
    }

    private void buildInterface() {
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        formPanel.add(new JLabel("标题:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("分类:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("优先级:"));
        formPanel.add(priorityBox);
        formPanel.add(new JLabel("截止日期:"));
        formPanel.add(dueField);
        formPanel.add(new JLabel("(yyyy-MM-dd)"));

        JButton addButton = new JButton("添加");
        JButton updateButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton doneButton = new JButton("完成 / 取消完成");
        JButton clearButton = new JButton("清空输入");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(doneButton);
        buttonPanel.add(clearButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addTask();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTask();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteTask();
            }
        });

        doneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleDone();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(table.getSelectedRow());
            }
        });

        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        listPanel.add(statusLabel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(listPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(pomodoroPanel, BorderLayout.SOUTH);
    }

    private void addTask() {
        String title = titleField.getText().trim();
        if (title.length() == 0) {
            showMessage("标题不能为空。");
            return;
        }
        if (!checkDueDate()) {
            return;
        }

        Task task = new Task(
                0,
                title,
                categoryField.getText().trim(),
                (String) priorityBox.getSelectedItem(),
                dueField.getText().trim(),
                false
        );

        try {
            store.add(task);
            clearForm();
            loadTasks();
        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }

    private void updateTask() {
        if (selectedId < 0) {
            showMessage("请先在表格中选择一个任务。");
            return;
        }

        String title = titleField.getText().trim();
        if (title.length() == 0) {
            showMessage("标题不能为空。");
            return;
        }
        if (!checkDueDate()) {
            return;
        }

        Task task = new Task(
                selectedId,
                title,
                categoryField.getText().trim(),
                (String) priorityBox.getSelectedItem(),
                dueField.getText().trim(),
                selectedDone
        );

        try {
            store.update(task);
            clearForm();
            loadTasks();
        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }

    private void deleteTask() {
        if (selectedId < 0) {
            showMessage("请先在表格中选择一个任务。");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "确定要删除这个任务吗？",
                "删除任务",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            try {
                store.delete(selectedId);
                clearForm();
                loadTasks();
            } catch (RuntimeException e) {
                showMessage(e.getMessage());
            }
        }
    }

    private void toggleDone() {
        if (selectedId < 0) {
            showMessage("请先在表格中选择一个任务。");
            return;
        }

        try {
            store.setDone(selectedId, !selectedDone);
            clearForm();
            loadTasks();
        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }

    private boolean checkDueDate() {
        String dueDate = dueField.getText().trim();
        if (dueDate.length() == 0) {
            return true;
        }
        if (!dueDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showMessage("截止日期格式应为 yyyy-MM-dd，例如 2026-12-01。");
            return false;
        }
        return true;
    }

    private void fillForm(int row) {
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        selectedDone = "已完成".equals(tableModel.getValueAt(row, 5));
        titleField.setText(tableModel.getValueAt(row, 1).toString());
        categoryField.setText(tableModel.getValueAt(row, 2).toString());
        priorityBox.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        dueField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void clearForm() {
        selectedId = -1;
        selectedDone = false;
        titleField.setText("");
        categoryField.setText("");
        dueField.setText("");
        priorityBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private void loadTasks() {
        tableModel.setRowCount(0);
        int doneCount = 0;

        try {
            ArrayList<Task> tasks = store.findAll();
            for (int i = 0; i < tasks.size(); i++) {
                Task task = tasks.get(i);
                if (task.isDone()) {
                    doneCount++;
                }
                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        task.getCategory(),
                        task.getPriority(),
                        task.getDueDate(),
                        task.getStatus()
                });
            }
            statusLabel.setText("共 " + tasks.size() + " 个任务，已完成 " + doneCount + " 个。");
        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }
}
