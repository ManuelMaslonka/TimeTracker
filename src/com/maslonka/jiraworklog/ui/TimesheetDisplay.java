package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

final class TimesheetDisplay {
    private final TimesheetView view;
    private final TimesheetControls controls;
    private boolean connectionRequired;
    private boolean busy;

    TimesheetDisplay(TimesheetView view, TimesheetControls controls) {
        this.view = view;
        this.controls = controls;
    }

    boolean busy() { return busy; }
    boolean ready() { return !busy && !connectionRequired; }
    void connected() { connectionRequired = false; showSelected(); }
    void report(WorklogReport report, WorklogPeriod period) {
        connected();
        view.table.showReport(report);
        view.timeline.showReport(period, report);
        updateControls();
    }

    void connectionSetup(String message) {
        connectionRequired = true;
        view.welcome.explain(message);
        view.status.setText(" ");
        view.details.clear();
        showSelected();
        updateControls();
    }

    void showSelected() {
        var selected = controls.view.getSelectedItem();
        var mode = selected instanceof TimesheetViewMode chosen ? chosen : TimesheetViewMode.TABLE;
        view.layout.show(view.cards, connectionRequired ? TimesheetView.CONNECTION : mode.name());
    }

    private void updateControls() { controls.enable(ready(), !busy); view.welcome.setBusy(busy); }
    void busy(boolean busy) {
        this.busy = busy;
        updateControls();
        var day = view.details.selection();
        if (day != null) view.details.display(day, view.table.entriesFor(day.key(), day.day()), !busy);
    }

    void message(String message) { view.status.setText(message); }
}
