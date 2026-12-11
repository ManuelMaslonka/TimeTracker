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
        else SwingUtilities.invokeLater(() -> { if (!project.isDisposed()) reload(); });
    }

    void reload() { if (!display.busy()) start(null); }
    void refreshIfReady() { if (JiraConnection.configuredSite() != null) reload(); }

    void run(PendingWorklog change, String success) {
        var site = JiraConnection.configuredSite();
        if (site == null || display.busy() && !display.pending.saving()) return;
        boolean first = !display.pending.saving();
        display.pending.enqueue(new TimesheetPendingPreview.Write(site, change, success), period.current());
        if (first) start(display.pending.next());
        else display.message(WorklogQueueStatus.saving(display.pending.size()));
    }

    private void start(TimesheetPendingPreview.Write write) {
        var site = write == null ? JiraConnection.configuredSite() : write.site();
        if (site == null) { display.connectionSetup(text("enter.your.jira.url.email.and.api.token")); return; }
        display.busy(true);
        display.message(write == null ? text("loading.timesheet") : WorklogQueueStatus.saving(display.pending.size()));
        WorklogRefresh.start(site, period.current(), write == null ? null : write.change().write(),
                write == null ? "" : write.success(), result -> finish(result, write != null));
    }

    private void finish(WorklogRefresh.Result result, boolean saved) {
        if (project.isDisposed()) return;
        WorklogQueueStatus.finish(display, period.current(), result, saved);
        if (!display.pending.saving()) { display.busy(false); return; }
        start(display.pending.next());
        display.message(result.message() + " · " + WorklogQueueStatus.saving(display.pending.size()));
    }
}
