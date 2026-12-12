package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.*;

final class TimesheetSession {
    private final Project project;
    private final TimesheetHolidays holidays = new TimesheetHolidays(this);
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
        selection = new WorklogDaySelection(view.table, view.details, controls.add::isEnabled, entryActions::log);
    }

    JPanel toolbar(Runnable progressSettings) {
        WorklogSettingsMenu.bind(controls.settings, project, this::openConnection, progressSettings,
                this::editCapacity, () -> holidays.load(true));
        controls.bind(view, display, requests::reload, entryActions::add);
        period.onChange(() -> { holidays.load(false); requests.reload(); });
        return controls.toolbar();
    }

    void initialize() {
        period.show(period.current());
        requests.initialize();
        if (project != null) holidays.load(false);
    }

    void editDayOff(java.time.LocalDate day) {
        if (DayOffManager.edit(project, day)) holidays.repaint();
    }

    private void editCapacity() {
        if (WorkCapacityDialog.edit(project)) holidays.load(false);
    }

    void openConnection() {
        if (!JiraConnection.configure(project)) return;
        display.connected();
        period.show(period.current());
        requests.reload();
    }
}
