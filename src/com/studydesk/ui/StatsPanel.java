package com.studydesk.ui;

import com.studydesk.model.DailyStat;
import com.studydesk.service.StatisticsService;
import com.studydesk.util.DateUtils;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard with today's key numbers, two Java2D charts and a compact table.
 */
public class StatsPanel extends JPanel {
    private final StatisticsService statisticsService;

    private final JLabel todayDoneValue = new JLabel("0");
    private final JLabel todayFocusValue = new JLabel("0");
    private final JLabel totalValue = new JLabel("0");
    private final JLabel rateValue = new JLabel("0.0%");
    private final JLabel streakLabel = new JLabel(" ");

    private final BarChartPanel focusChart = new BarChartPanel(
            "最近 7 天专注分钟", new Color(64, 130, 230), DailyStat::getFocusMinutes);
    private final BarChartPanel taskChart = new BarChartPanel(
            "最近 7 天完成任务", new Color(46, 160, 100), DailyStat::getCompletedTasks);
    private final DailyTableModel tableModel = new DailyTableModel();
    private final JTable table = new JTable(tableModel);

    public StatsPanel(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
        buildUi();
        refresh();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = UiUtils.label("学习统计", UiUtils.FONT_TITLE);
        JLabel subtitle = UiUtils.label(
                "数据来自本地 SQLite，按自然日统计；专注分钟只计算完整的番茄时段。",
                UiUtils.FONT_SMALL);
        subtitle.setForeground(UiUtils.MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.add(statCard("今日完成任务", todayDoneValue));
        cards.add(statCard("今日专注", todayFocusValue));
        cards.add(statCard("任务总数", totalValue));
        cards.add(statCard("完成率", rateValue));

        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.add(header, BorderLayout.NORTH);
        north.add(cards, BorderLayout.CENTER);

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
        charts.add(wrapChart(focusChart));
        charts.add(wrapChart(taskChart));

        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(0, 190));

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBorder(UiUtils.cardBorder());
        JLabel tableTitle = UiUtils.label("每日明细", UiUtils.FONT_SECTION);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.add(charts, BorderLayout.CENTER);
        center.add(tableCard, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new BorderLayout());
        streakLabel.setFont(UiUtils.FONT_SMALL);
        streakLabel.setForeground(UiUtils.MUTED);
        footer.add(streakLabel, BorderLayout.WEST);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel wrapChart(BarChartPanel chart) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(UiUtils.cardBorder());
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }

    private JPanel statCard(String title, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(UiUtils.cardBorder());
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiUtils.FONT_SMALL);
        titleLabel.setForeground(UiUtils.MUTED);
        valueLabel.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 26));
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Reloads all numbers; called when the tab becomes visible and after data
     * changes from the task/timer tabs.
     */
    public void refresh() {
        List<DailyStat> recent = statisticsService.recentDays(7);
        todayDoneValue.setText(String.valueOf(statisticsService.todayCompleted()));
        todayFocusValue.setText(DateUtils.formatDuration(statisticsService.todayFocusMinutes()));
        totalValue.setText(String.valueOf(statisticsService.totalTasks()));
        rateValue.setText(String.format("%.1f%%", statisticsService.completionRate()));
        focusChart.setStats(recent);
        taskChart.setStats(recent);
        tableModel.setStats(recent);
        streakLabel.setText("连续学习 " + statisticsService.currentStreak() + " 天"
                + "    最近 7 天专注 " + DateUtils.formatDuration(statisticsService.totalFocusMinutes(7)));
    }

    private static class DailyTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"日期", "完成任务", "专注分钟"};
        private List<DailyStat> stats = new ArrayList<>();

        void setStats(List<DailyStat> stats) {
            this.stats = stats == null ? new ArrayList<>() : new ArrayList<>(stats);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return stats.size();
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
            return columnIndex == 0 ? String.class : Integer.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            DailyStat stat = stats.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return DateUtils.formatDate(stat.getDate());
                case 1:
                    return stat.getCompletedTasks();
                case 2:
                    return stat.getFocusMinutes();
                default:
                    return "";
            }
        }
    }
}
