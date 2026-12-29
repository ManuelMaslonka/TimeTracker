package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueTimeSummary extends Look.Box {
    private static final String LOGGED_LABEL = "issue.activity.logged";
    private final JBLabel logged = new JBLabel();
    private final JBLabel original = new JBLabel();
    private final JBLabel remaining = new JBLabel();
    private final EstimateComparison progress = new EstimateComparison();

    IssueTimeSummary(JButton editEstimates) {
        super(new BorderLayout(), TimelineColors.PANEL);
        setBorder(com.intellij.util.ui.JBUI.Borders.empty(8, 6));
        var metrics = new JPanel(new CommandRow());
        metrics.setOpaque(false);
        metrics.add(metric(LOGGED_LABEL, logged));
        metrics.add(metric("issue.worklog.original", original));
        metrics.add(metric("dashboard.estimate", remaining));
        metrics.add(CommandRow.atEnd(editEstimates));
        add(metrics, BorderLayout.NORTH);
        add(progress, BorderLayout.CENTER);
        clear();
    }

    private static JPanel metric(String caption, JLabel value) {
        var metric = new JPanel(new BorderLayout(0, 3));
        metric.setOpaque(false);
        metric.setBorder(com.intellij.util.ui.JBUI.Borders.emptyRight(12));
        var label = new JBLabel(text(caption));
        label.setForeground(Look.MUTED);
        label.setFont(label.getFont().deriveFont(label.getFont().getSize2D() * .85f));
        value.setFont(value.getFont().deriveFont(java.awt.Font.BOLD, value.getFont().getSize2D() * 1.3f));
        value.getAccessibleContext().setAccessibleName(label.getText());
        metric.add(label, BorderLayout.NORTH);
        metric.add(value, BorderLayout.CENTER);
        return metric;
    }

    void clear() {
        setVisible(false);
    }

    void showEstimates(IssueDetails issue, List<IssueWorklog> worklogs) {
        Long actual = issue.loggedSeconds();
        if (actual == null && worklogs != null) actual = worklogs.stream().mapToLong(IssueWorklog::seconds).sum();
        Long plan = issue.originalSeconds();
        logged.setText(duration(actual));
        original.setText(duration(plan));
        remaining.setText(duration(issue.remainingSeconds()));
        progress.show(actual, plan);
        setVisible(true);
    }

    static String duration(Long seconds) {
        return seconds == null || seconds < 0 ? "—" : new WorklogDuration(seconds).exact();
    }

}
