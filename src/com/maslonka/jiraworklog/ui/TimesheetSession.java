package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.*;

final class TimesheetSession {
    private final Project project;
    final TimesheetControls controls = new TimesheetControls();
    final TimesheetView view;
    final TimesheetPeriod period;
    final TimesheetDisplay display;
    final TimesheetRequests requests;
    final TimesheetEntryActions entryActions;
    final WorklogDaySelection selection;

    TimesheetSession(Project project) {
        this.project = project;
        view = new TimesheetView(this);
        period = new TimesheetPeriod(project, controls, view);
        display = new TimesheetDisplay(view, controls);
        requests = new TimesheetRequests(project, display, period);
        var edits = new WorklogEdits(project, view.table, requests::run);
        entryActions = new TimesheetEntryActions(view, controls, edits);
        selection = new WorklogDaySelection(view.table, view.details, controls.reload::isEnabled, entryActions::log);
    }

    JPanel toolbar(Runnable progressSettings) {
        WorklogSettingsMenu.bind(controls.settings, project, this::openConnection, progressSettings);
        controls.bind(view, display, requests::reload, entryActions::add);
        period.onChange(requests::reload);
        return controls.toolbar();
    }

    void initialize() {
        period.show(period.current());
        requests.initialize();
    }

    void openConnection() {
        if (!JiraConnection.configure(project)) return;
        display.connected();
        period.show(period.current());
        requests.reload();
    }
}
