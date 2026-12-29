package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueConnections;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import org.junit.Test;

import javax.swing.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class IssueTimeSummaryTest {
    @Test
    public void comparesJiraLoggedTimeAgainstTheOriginalEstimate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var issue = new IssueDetails("DEMO-1", "Example", "", "", "", "", "", "", "", "", "", "", "", "",
                    List.of(), 7200L, 1800L, new IssueConnections(null, false, false, List.of(), List.of()), 9000L, List.of(), null);
            var detail = new IssueDetailView();
            var overview = detail.overview();
            var view = detail.timeSummary;
            assertTrue(SwingUtilities.isDescendingFrom(detail.summaryLog, overview));
            view.showEstimates(issue, List.of(new IssueWorklog("1", "Sam", "sam", OffsetDateTime.parse("2026-12-07T10:00:00+01:00"), 3600, true)));
            var labels = new ArrayList<String>();
            SwingLabels.collectLabels(view, labels);
            assertTrue(labels.containsAll(List.of("Logged time", "2h 30m")));
            assertTrue(labels.containsAll(List.of("Original estimate", "2h")));
            assertTrue(labels.containsAll(List.of("Remaining estimate", "30m")));
            assertTrue(labels.contains("2h 30m / 2h · 125%"));
        });
    }

    @Test
    public void showsANeutralBarWithoutAnOriginalEstimate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var issue = new IssueDetails("DEMO-1", "Example", "", "", "", "", "", "", "", "", "", "", "", "",
                    List.of(), null, 1800L, new IssueConnections(null, false, false, List.of(), List.of()), 9000L, List.of(), null);
            var view = new IssueTimeSummary(new JButton("Edit estimates"));
            view.showEstimates(issue, List.of());
            var progress = (JPanel) view.getComponent(1);
            var bar = ((java.awt.BorderLayout) progress.getLayout()).getLayoutComponent(java.awt.BorderLayout.CENTER);
            assertTrue(view.isVisible() && bar.isVisible());
            var labels = new ArrayList<String>();
            SwingLabels.collectLabels(view, labels);
            assertTrue(labels.contains("Original estimate not set"));
        });
    }

}
