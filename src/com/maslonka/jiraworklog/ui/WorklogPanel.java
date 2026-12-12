package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.*;
import java.awt.BorderLayout;
import java.util.function.Consumer;

final class WorklogPanel extends JPanel {
    private final transient TimesheetSession session;

    WorklogPanel(Project project, Runnable progressSettings) {
        super(new BorderLayout());
        session = new TimesheetSession(project);
        add(session.toolbar(progressSettings), BorderLayout.NORTH);
        add(session.view.cards, BorderLayout.CENTER);
        add(new WorklogQueuePane(session), BorderLayout.SOUTH);
        add(session.view.details, BorderLayout.EAST);
        session.initialize();
    }

    void onOpenIssue(Consumer<WorklogReport.Issue> openIssue) { session.selection.onOpenIssue(openIssue); }
    Runnable returnToIssue(String key) { return WorklogRowRestore.capture(session.view.table, session.period::current, key); }
    void openDay(int row, int column) { session.selection.openDay(row, column); }
    void refreshAfterIssueWorklog() { session.requests.refreshIfReady(); }
    void logForTask(String key) { session.entryActions.forTask(key); }
    void showReport(WorklogReport report) { session.display.report(report, session.period.current()); }
    void showConnectionSetup() {
        session.display.connectionSetup(com.maslonka.jiraworklog.i18n.Texts.text("enter.your.jira.url.email.and.api.token"));
    }
}
