package com.studydesk.ui;

import com.studydesk.model.Task;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Small shared UI helpers. Keeping fonts and dialogs here makes the panels
 * visually consistent and avoids duplicated magic strings.
 */
public final class UiUtils {
    public static final Font FONT_BASE = new Font("Microsoft YaHei UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Microsoft YaHei UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Microsoft YaHei UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Microsoft YaHei UI", Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font("Microsoft YaHei UI", Font.BOLD, 16);
    public static final Font FONT_CLOCK = new Font("Consolas", Font.BOLD, 78);
    public static final Color MUTED = new Color(110, 110, 110);
    public static final Color DANGER = new Color(190, 45, 45);
    public static final Color SUCCESS = new Color(28, 120, 70);
    public static final Color BORDER = new Color(218, 220, 224);

    private UiUtils() {
    }

    public static void installGlobalFonts() {
        UIManager.put("Label.font", FONT_BASE);
        UIManager.put("Button.font", FONT_BASE);
        UIManager.put("TextField.font", FONT_BASE);
        UIManager.put("TextArea.font", FONT_BASE);
        UIManager.put("ComboBox.font", FONT_BASE);
        UIManager.put("Table.font", FONT_BASE);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TabbedPane.font", FONT_BASE);
        UIManager.put("Menu.font", FONT_BASE);
        UIManager.put("MenuItem.font", FONT_BASE);
        UIManager.put("OptionPane.messageFont", FONT_BASE);
        UIManager.put("OptionPane.buttonFont", FONT_BASE);
        UIManager.put("Spinner.font", FONT_BASE);
        UIManager.put("CheckBox.font", FONT_BASE);
    }

    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BASE);
        button.setFocusPainted(false);
        return button;
    }

    public static JLabel label(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18));
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "出错了", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        int choice = JOptionPane.showConfirmDialog(
                parent, message, "请确认", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    /**
     * Builds a compact HTML tooltip for a table row.
     */
    public static String taskTooltip(Task task) {
        if (task == null) {
            return null;
        }
        StringBuilder html = new StringBuilder("<html><b>");
        html.append(escapeHtml(task.getTitle())).append("</b><br>");
        html.append("分类：").append(escapeHtml(task.getCategory())).append("<br>");
        html.append("优先级：").append(task.getPriority().getLabel()).append("<br>");
        html.append("截止日期：")
                .append(task.getDueDate() == null ? "未设置" : task.getDueDate())
                .append("<br>");
        html.append("状态：").append(task.getStatus().getLabel());
        String description = task.getDescription();
        if (description != null && !description.isBlank()) {
            String preview = description.length() > 120
                    ? description.substring(0, 120) + "…" : description;
            html.append("<br><br>").append(escapeHtml(preview).replace("\n", "<br>"));
        }
        html.append("</html>");
        return html.toString();
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static void tuneTable(JTable table) {
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
    }
}
