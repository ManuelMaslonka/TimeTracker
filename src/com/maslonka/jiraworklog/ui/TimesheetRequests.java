package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetRequests {
    private final Project project;
    private final TimesheetDisplay display;
    private final TimesheetPeriod period;

    TimesheetRequests(Project project, TimesheetDisplay display, TimesheetPeriod period) {
        this.project = project;
        this.display = display;
        this.period = period;
    }

    void initialize() {
        if (project == null) return;
        if (JiraConnection.configuredSite() == null) display.connectionSetup(text("enter.your.jira.url.email.and.api.token"));
        else SwingUtilities.invokeLater(() -> {
            if (!project.isDisposed() && !display.busy()) reload();
        });
    }

    void reload() { run(null, ""); }
    void refreshIfReady() { if (display.ready()) reload(); }

    void run(WorklogChange change, String success) {
        var site = JiraConnection.configuredSite();
        if (site == null) {
            display.connectionSetup(text("enter.your.jira.url.email.and.api.token"));
            return;
        }
        display.busy(true);
        display.message(text(change == null ? "loading.timesheet" : "saving.changes.to.jira"));
        WorklogRefresh.start(site, period.current(), change, success, this::finish);
    }

    private void finish(WorklogRefresh.Result result) {
        if (project.isDisposed()) return;
        if (result.needsConnection()) display.connectionSetup(result.message());
        else {
            if (result.report() != null) display.report(result.report(), period.current());
            display.message(result.message());
        }
        display.busy(false);
    }
}
