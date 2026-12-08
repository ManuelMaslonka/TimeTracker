package com.maslonka.jiraworklog.ui;

import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentManager;
import com.intellij.ui.content.ContentManagerEvent;
import com.intellij.ui.content.ContentManagerListener;

final class JiraIssuesNavigation {
    private JiraIssuesNavigation() {}

    static void bind(ContentManager manager, Content issuesTab, Content worklogTab, WorklogPanel worklog,
                     IssueSplitPane split, JiraIssueDetailPanel detail, Runnable refreshIssues) {
        worklog.onOpenIssue(issue -> {
            String site = JiraConnection.configuredSite();
            if (site == null) return;
            var returnToRow = worklog.returnToIssue(issue.key());
            manager.setSelectedContent(issuesTab);
            split.showDetail();
            detail.open(site, new com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue(
                    issue.key(), issue.summary(), issue.type(), "", "", null));
            detail.onReturnToTimesheet(() -> {
                manager.setSelectedContent(worklogTab);
                javax.swing.SwingUtilities.invokeLater(returnToRow);
            });
        });
        manager.addContentManagerListener(new ContentManagerListener() {
            @Override
            public void selectionChanged(@org.jetbrains.annotations.NotNull ContentManagerEvent event) {
                if (manager.getSelectedContent() == issuesTab) {
                    refreshIssues.run();
                }
            }
        });
    }
}
