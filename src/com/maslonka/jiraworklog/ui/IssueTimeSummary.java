package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueWorklog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueTimeSummary extends JPanel {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final JBLabel logged = new JBLabel();
    private final JBLabel original = new JBLabel();
    private final JBLabel remaining = new JBLabel();
    private final JBLabel comparison = new JBLabel();
    private final EstimateBar bar = new EstimateBar();

    IssueTimeSummary(JButton log) {
        super(new BorderLayout());
        setOpaque(false);
        var metrics = new JPanel(new CommandRow());
        metrics.setOpaque(false);
        metrics.add(logged);
        metrics.add(original);
        metrics.add(remaining);
        metrics.add(log);
        var progress = new JPanel(new BorderLayout(0, JBUI.scale(3)));
        progress.setOpaque(false);
        progress.setBorder(JBUI.Borders.empty(2, 6, 6, 6));
        progress.add(bar, BorderLayout.CENTER);
        progress.add(comparison, BorderLayout.SOUTH);
        add(metrics, BorderLayout.NORTH);
        add(progress, BorderLayout.CENTER);
        clear();
    }

    void clear() {
        setVisible(false);
    }

    void showEstimates(IssueDetails issue, List<IssueWorklog> worklogs) {
        Long actual = issue.loggedSeconds();
        if (actual == null && worklogs != null) actual = worklogs.stream().mapToLong(IssueWorklog::seconds).sum();
        Long plan = issue.originalSeconds();
        logged.setText(text("issue.activity.logged") + ": " + duration(actual));
        original.setText(text("issue.worklog.original") + ": " + duration(plan));
        remaining.setText(text("dashboard.estimate") + ": " + duration(issue.remainingSeconds()));
        boolean comparable = actual != null && actual >= 0 && plan != null && plan > 0;
        if (comparable) {
            double ratio = (double) actual / plan;
            String value = duration(actual) + " / " + duration(plan) + " · " + Math.round(100 * ratio) + "%";
            comparison.setText(value);
            bar.showRatio(ratio, value);
        } else {
            String reason = text(plan == null || plan <= 0 ? "issue.activity.no.plan" : "issue.activity.no.logged");
            comparison.setText(reason);
            bar.showRatio(0, reason);
        }
        setVisible(true);
    }

    static JComponent worklogTab(List<IssueWorklog> worklogs, JButton log) {
        var panel = new JPanel(new BorderLayout());
        var commands = new JPanel(new CommandRow());
        commands.add(log);
        panel.add(commands, BorderLayout.NORTH);
        Object[][] rows = worklogs == null ? new Object[0][] : worklogs.stream().map(entry -> new Object[]{
                entry.started().atZoneSameInstant(WorklogPeriod.ZONE).format(DATE_TIME),
                entry.author().isBlank() ? text("issue.worklog.unknown") : entry.author(),
                duration(entry.seconds())
        }).toArray(Object[][]::new);
        panel.add(tableOrMessage(worklogs, rows, "issue.activity.date", "issue.activity.author", "issue.activity.logged"));
        return panel;
    }

    static JComponent dailyTab(List<IssueWorklog> worklogs) {
        var days = new TreeMap<LocalDate, Long>(Comparator.reverseOrder());
        if (worklogs != null) {
            for (var entry : worklogs) {
                var day = entry.started().atZoneSameInstant(WorklogPeriod.ZONE).toLocalDate();
                days.merge(day, entry.seconds(), Long::sum);
            }
        }
        var rows = days.entrySet().stream().map(entry -> new Object[]{
                entry.getKey().toString(), duration(entry.getValue())
        }).toArray(Object[][]::new);
        var panel = new JPanel(new BorderLayout());
        var hint = new JBLabel(text("issue.activity.visible"));
        hint.setBorder(JBUI.Borders.empty(4, 8));
        panel.add(hint, BorderLayout.NORTH);
        panel.add(tableOrMessage(worklogs, rows, "issue.activity.date", "issue.activity.logged"));
        return panel;
    }

    private static JComponent tableOrMessage(List<IssueWorklog> worklogs, Object[][] rows, String... columns) {
        if (rows.length == 0) return new JBLabel(text(worklogs == null ? "issue.worklog.unavailable" : "no.entries"),
                SwingConstants.CENTER);
        var labels = java.util.Arrays.stream(columns).map(key -> text(key)).toArray(String[]::new);
        var table = new JBTable(new DefaultTableModel(rows, labels) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        var renderer = new javax.swing.table.DefaultTableCellRenderer();
        renderer.putClientProperty("html.disable", true);
        table.setDefaultRenderer(Object.class, renderer);
        table.setShowGrid(false);
        table.setRowHeight(JBUI.scale(24));
        return new JBScrollPane(table);
    }

    private static String duration(Long seconds) {
        return seconds == null || seconds < 0 ? "—" : new WorklogDuration(seconds).exact();
    }

    private static final class EstimateBar extends JPanel {
        private double ratio;

        EstimateBar() {
            setOpaque(false);
            setPreferredSize(JBUI.size(180, 12));
        }

        void showRatio(double ratio, String value) {
            this.ratio = ratio;
            getAccessibleContext().setAccessibleName(text("issue.worklog.progress") + " · " + value);
            setToolTipText(value);
            repaint();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            var paint = (Graphics2D) graphics.create();
            try {
                paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int height = Math.min(getHeight(), JBUI.scale(8));
                int y = (getHeight() - height) / 2;
                paint.setColor(JBColor.border());
                paint.fillRoundRect(0, y, getWidth(), height, height, height);
                paint.setColor(ratio > 1 ? new JBColor(0x9E510F, 0xDE9A61) : new JBColor(0x287359, 0x67B59A));
                paint.fillRoundRect(0, y, (int) Math.round(getWidth() * Math.min(1, ratio)), height, height, height);
            } finally {
                paint.dispose();
            }
        }
    }
}
