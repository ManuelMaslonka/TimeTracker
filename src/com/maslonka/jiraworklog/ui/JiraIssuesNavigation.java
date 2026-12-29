package com.maslonka.jiraworklog.ui;

import javax.swing.JComponent;

final class JiraIssuesNavigation {
    private JiraIssuesNavigation() {}

    static void bind(Workbench bench, JComponent issues, WorklogPanel worklog, ProgressPanel progress, IssueSplitPane split, JiraIssueDetailPanel detail) {
        worklog.onOpenIssue(issue -> {
            String site = JiraConnection.configuredSite();
            if (site == null) return;
            var returnToRow = worklog.returnToIssue(issue.key());
            bench.select(issues);
            split.showDetail();
            detail.open(site, new com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue(
                    issue.key(), issue.summary(), issue.type(), "", "", null));
            detail.onReturnToTimesheet(() -> {
                bench.select(worklog);
                javax.swing.SwingUtilities.invokeLater(returnToRow);
            });
        });
        progress.onOpenIssue(key -> {
            String site = JiraConnection.configuredSite();
            if (site == null) return;
            bench.select(issues);
            split.showDetail();
            detail.open(site, new com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue(key, "", "", "", "", null));
        });
    }
}
