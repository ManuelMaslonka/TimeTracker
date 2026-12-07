package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueTimeSummary extends JPanel {
    private static final String LOGGED_LABEL = "issue.activity.logged";
    private final JBLabel logged = new JBLabel();
    private final JBLabel original = new JBLabel();
    private final JBLabel remaining = new JBLabel();
    private final EstimateComparison progress = new EstimateComparison();

    IssueTimeSummary(JButton log, JButton editEstimates) {
        super(new BorderLayout());
        setOpaque(false);
        var metrics = new JPanel(new CommandRow());
        metrics.setOpaque(false);
        metrics.add(logged);
        metrics.add(original);
        metrics.add(remaining);
        metrics.add(log);
        metrics.add(editEstimates);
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
        logged.setText(text(LOGGED_LABEL) + ": " + duration(actual));
        original.setText(text("issue.worklog.original") + ": " + duration(plan));
        remaining.setText(text("dashboard.estimate") + ": " + duration(issue.remainingSeconds()));
        progress.show(actual, plan);
        setVisible(true);
    }

    static String duration(Long seconds) {
        return seconds == null || seconds < 0 ? "—" : new WorklogDuration(seconds).exact();
    }

}
