package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;

import javax.swing.JPanel;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesContent {
    private JiraIssuesContent() {}

    static void addTo(Workbench bench, Project project, WorklogPanel timesheet, ProgressPanel progress) {
        var sections = new JiraIssueSections();
        var detail = new JiraIssueDetailPanel(project, sections::refresh, timesheet::refreshAfterIssueWorklog);
        var split = sections.create(project, detail);
        var toolbar = JiraIssuesToolbar.create(project, split, detail, sections::refresh);
        var view = new JPanel(new BorderLayout());
        toolbar.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID), com.intellij.util.ui.JBUI.Borders.empty(5, 8)));
        view.add(toolbar, BorderLayout.NORTH);
        view.add(split, BorderLayout.CENTER);
        Look.surface(view);
        Look.surface(split);
        Look.surface(detail);
        bench.addView(text("dashboard.title"), view, sections::refresh);
        JiraIssuesNavigation.bind(bench, view, timesheet, progress, split, detail);
    }
}
