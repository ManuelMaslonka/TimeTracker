package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentManager;

import javax.swing.JPanel;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesContent {
    private JiraIssuesContent() {}

    static void addTo(ContentManager manager, Project project, WorklogPanel timesheet, Content timesheetTab) {
        var sections = new JiraIssueSections();
        var detail = new JiraIssueDetailPanel(project, sections::refresh, timesheet::refreshAfterIssueWorklog);
        var split = sections.create(project, detail);
        var toolbar = JiraIssuesToolbar.create(project, split, detail, sections::refresh);
        var view = new JPanel(new BorderLayout());
        view.add(toolbar, BorderLayout.NORTH);
        view.add(split, BorderLayout.CENTER);
        var issuesTab = manager.getFactory().createContent(view, text("dashboard.title"), false);
        manager.addContent(issuesTab);
        JiraIssuesNavigation.bind(manager, issuesTab, timesheetTab, timesheet, split, detail, sections::refresh);
    }
}
