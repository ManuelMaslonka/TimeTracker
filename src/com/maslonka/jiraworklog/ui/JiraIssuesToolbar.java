package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;

import javax.swing.JButton;
import javax.swing.JPanel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesToolbar {
    private static final String OPEN_ISSUE_LABEL = "issue.quick.open";
    private JiraIssuesToolbar() {}

    static JPanel create(Project project, IssueSplitPane split, JiraIssueDetailPanel detail, Runnable refreshIssues) {
        var toolbar = new JPanel(new CommandRow());
        var reload = new JButton(com.intellij.icons.AllIcons.Actions.Refresh);
        reload.setToolTipText(text("refresh"));
        reload.getAccessibleContext().setAccessibleName(text("refresh"));
        reload.addActionListener(_ -> refreshIssues.run());
        toolbar.add(reload);
        IssueDetailPlacementControl.addTo(toolbar, split);
        addIssueSearch(toolbar, project, split, detail);
        return toolbar;
    }

    private static void addIssueSearch(JPanel toolbar, Project project, IssueSplitPane split, JiraIssueDetailPanel detail) {
        var findIssue = new JButton(text(OPEN_ISSUE_LABEL));
        findIssue.addActionListener(_ -> {
            String site = JiraConnection.configuredSite();
            if (site == null) {
                com.intellij.openapi.ui.Messages.showWarningDialog(project, text("connect.to.jira.first"), text(OPEN_ISSUE_LABEL));
                return;
            }
            var issue = IssuePicker.choose(project, "", text(OPEN_ISSUE_LABEL));
            if (issue == null || !java.util.Objects.equals(site, JiraConnection.configuredSite())) return;
            split.showDetail();
            detail.open(site, new com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue(
                    issue.key(), issue.summary(), "", "", "", null));
        });
        toolbar.add(findIssue, 0);
    }
}
