package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

final class JiraIssueDetailPanel extends IssueSurface {
    private final transient IssueDetailSession session;

    JiraIssueDetailPanel(Project project, Runnable refreshLists, Runnable refreshTimesheet) {
        super(new BorderLayout());
        session = new IssueDetailSession(project, refreshLists, refreshTimesheet);
        setBorder(JBUI.Borders.empty(12, 14));
        add(session.view.overview(), BorderLayout.NORTH);
        session.view.tabs.setPreferredSize(new java.awt.Dimension(0, JBUI.scale(190)));
        add(session.view.tabs, BorderLayout.CENTER);
        add(session.view.footer, BorderLayout.SOUTH);
    }

    void open(String site, DashboardIssue issue) { session.navigation.open(site, issue); }
    void onClose(Runnable action) { session.navigation.onClose(action); }
    void onReturnToTimesheet(Runnable action) { session.navigation.onReturnToTimesheet(action); }
}
