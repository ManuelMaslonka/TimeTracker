package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueConnections;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueWorklog;
import org.junit.Test;

import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class IssueTimeSummaryTest {
    @Test
    public void comparesJiraLoggedTimeAgainstTheOriginalEstimate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var issue = new IssueDetails("DEMO-1", "Example", "", "", "", "", "", "", "", "", "", "", "",
                    List.of(), 7200L, 1800L, new IssueConnections(null, false, false, List.of(), List.of()), 9000L);
            var log = new JButton("Log time");
            var view = new IssueTimeSummary(log);
            assertTrue(SwingUtilities.isDescendingFrom(log, view));
            view.showEstimates(issue, List.of(new IssueWorklog("Sam", OffsetDateTime.parse("2026-12-07T10:00:00+01:00"), 3600)));
            var labels = new ArrayList<String>();
            collectLabels(view, labels);
            assertTrue(labels.contains("Logged time: 2h 30m"));
            assertTrue(labels.contains("Original estimate: 2h"));
            assertTrue(labels.contains("Remaining estimate: 30m"));
            assertTrue(labels.contains("2h 30m / 2h · 125%"));
        });
    }

    @Test
    public void showsANeutralBarWithoutAnOriginalEstimate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var issue = new IssueDetails("DEMO-1", "Example", "", "", "", "", "", "", "", "", "", "", "",
                    List.of(), null, 1800L, new IssueConnections(null, false, false, List.of(), List.of()), 9000L);
            var view = new IssueTimeSummary(new JButton("Log time"));
            view.showEstimates(issue, List.of());
            var progress = (JPanel) view.getComponent(1);
            var bar = ((java.awt.BorderLayout) progress.getLayout()).getLayoutComponent(java.awt.BorderLayout.CENTER);
            assertTrue(view.isVisible() && bar.isVisible());
            var labels = new ArrayList<String>();
            collectLabels(view, labels);
            assertTrue(labels.contains("Original estimate not set"));
        });
    }

    private static void collectLabels(Component component, List<String> labels) {
        if (component instanceof JLabel label) labels.add(label.getText());
        if (component instanceof Container parent) {
            for (var child : parent.getComponents()) collectLabels(child, labels);
        }
    }
}
