package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.*;
import java.awt.BorderLayout;
import java.util.function.Consumer;

final class WorklogPanel extends JPanel {
    private final transient TimesheetSession session;
    /** Belongs below all views, changes are sent to Jira from each of them. */
    final WorklogQueuePane footer;

    WorklogPanel(Project project, Runnable progressSettings) {
        super(new BorderLayout());
        session = new TimesheetSession(project);
        add(session.toolbar(progressSettings), BorderLayout.NORTH);
        var main = new JPanel(new BorderLayout());
        main.add(WorklogToolbar.heading(session.controls), BorderLayout.NORTH);
        main.add(session.view.cards, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
        Look.surface(this);
        footer = new WorklogQueuePane(session);
        add(session.view.details, BorderLayout.EAST);
        var toggle = session.controls.capacity.details;
        toggle.addActionListener(_ -> {
            if (toggle.isSelected()) session.display.showOverview();
            else session.view.details.clear();
        });
        session.view.details.addPropertyChangeListener("selection", event -> toggle.setSelected(event.getNewValue() != null));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            private boolean wide;
            @Override public void componentResized(java.awt.event.ComponentEvent event) {
                boolean next = getWidth() >= com.intellij.util.ui.JBUI.scale(1080);
                if (wide == next) return;
                wide = next;
                if (session.view.details.selection() != null) return;
                toggle.setSelected(wide);
                if (wide) session.display.showOverview();
                else session.view.details.clear();
            }
        });
        session.initialize();
    }

    javax.swing.JButton settings() { return session.controls.settings; }
    void onStatus(Runnable changed) { session.view.status.addPropertyChangeListener("text", _ -> changed.run()); }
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
