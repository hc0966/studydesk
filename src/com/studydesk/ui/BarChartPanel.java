package com.studydesk.ui;

import com.studydesk.model.DailyStat;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * A deliberately small Java2D bar chart. No chart library is used: this keeps
 * the project self-contained and demonstrates custom painting from the course.
 */
public class BarChartPanel extends JPanel {
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd");
    private static final int LEFT = 48;
    private static final int RIGHT = 18;
    private static final int TOP = 44;
    private static final int BOTTOM = 36;

    private final String title;
    private final Color barColor;
    private final ToIntFunction<DailyStat> valueExtractor;
    private List<DailyStat> stats = new ArrayList<>();

    public BarChartPanel(String title, Color barColor, ToIntFunction<DailyStat> valueExtractor) {
        this.title = title;
        this.barColor = barColor;
        this.valueExtractor = valueExtractor;
        setPreferredSize(new Dimension(430, 300));
        setMinimumSize(new Dimension(320, 240));
    }

    public void setStats(List<DailyStat> stats) {
        this.stats = stats == null ? new ArrayList<>() : new ArrayList<>(stats);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintChart(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintChart(Graphics2D g2) {
        int width = getWidth();
        int height = getHeight();
        int plotWidth = Math.max(1, width - LEFT - RIGHT);
        int plotHeight = Math.max(1, height - TOP - BOTTOM);

        g2.setFont(UiUtils.FONT_SECTION);
        g2.setColor(getForeground());
        g2.drawString(title, 16, 26);

        if (stats.isEmpty()) {
            g2.setFont(UiUtils.FONT_BASE);
            g2.setColor(UiUtils.MUTED);
            g2.drawString("暂无数据", LEFT, TOP + plotHeight / 2);
            return;
        }

        int maxValue = 1;
        for (DailyStat stat : stats) {
            maxValue = Math.max(maxValue, valueExtractor.applyAsInt(stat));
        }
        int axisMax = niceMax(maxValue);

        g2.setFont(UiUtils.FONT_SMALL);
        FontMetrics metrics = g2.getFontMetrics();
        g2.setStroke(new BasicStroke(1f));

        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            int y = TOP + plotHeight - (plotHeight * i / gridLines);
            g2.setColor(new Color(235, 237, 241));
            g2.draw(new Line2D.Double(LEFT, y, LEFT + plotWidth, y));
            g2.setColor(UiUtils.MUTED);
            String label = String.valueOf(axisMax * i / gridLines);
            int labelWidth = metrics.stringWidth(label);
            g2.drawString(label, LEFT - labelWidth - 8, y + metrics.getAscent() / 2 - 1);
        }

        g2.setColor(new Color(180, 184, 190));
        g2.draw(new Line2D.Double(LEFT, TOP + plotHeight, LEFT + plotWidth, TOP + plotHeight));

        int count = stats.size();
        double slot = plotWidth / (double) count;
        int barWidth = Math.max(10, (int) (slot * 0.55));
        for (int i = 0; i < count; i++) {
            DailyStat stat = stats.get(i);
            int value = Math.max(0, valueExtractor.applyAsInt(stat));
            int barHeight = (int) Math.round(plotHeight * (value / (double) axisMax));
            int x = (int) Math.round(LEFT + slot * i + (slot - barWidth) / 2.0);
            int y = TOP + plotHeight - barHeight;

            if (barHeight > 0) {
                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barWidth, barHeight, 6, 6);
                g2.setColor(barColor.darker());
                g2.drawRoundRect(x, y, barWidth, Math.max(1, barHeight), 6, 6);
            }

            g2.setColor(UiUtils.MUTED);
            String day = stat.getDate().format(DAY_FORMAT);
            int dayWidth = metrics.stringWidth(day);
            g2.drawString(day, (int) Math.round(LEFT + slot * i + (slot - dayWidth) / 2.0),
                    TOP + plotHeight + 20);

            if (value > 0) {
                String valueText = String.valueOf(value);
                int valueWidth = metrics.stringWidth(valueText);
                g2.drawString(valueText,
                        (int) Math.round(LEFT + slot * i + (slot - valueWidth) / 2.0),
                        Math.max(TOP + 10, y - 5));
            }
        }
    }

    /**
     * Rounds the axis to a friendly value such as 5, 10, 20, 80.
     */
    private int niceMax(int value) {
        if (value <= 5) {
            return 5;
        }
        if (value <= 10) {
            return 10;
        }
        int step = value <= 50 ? 10 : 20;
        return ((value + step - 1) / step) * step;
    }
}
