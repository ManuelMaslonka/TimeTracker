package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

final class TimesheetDisplay {
    private final TimesheetView view;
    private final TimesheetControls controls;
    private boolean connectionRequired;
    private boolean busy;
    final TimesheetPendingPreview pending;

    TimesheetDisplay(TimesheetView view, TimesheetControls controls) {
        this.view = view;
        this.controls = controls;
        pending = new TimesheetPendingPreview(view.table, this::report);
    }

    boolean busy() { return busy; }
    void connected() { connectionRequired = false; showSelected(); updateControls(); }
    void report(WorklogReport report, WorklogPeriod period) {
        connected();
        controls.capacity.show(period, report, pending.saving());
        view.table.showReport(report);
        view.timeline.showReport(period, report);
        view.updateDayEntries(controls.add.isEnabled());
    }

    void connectionSetup(String message) {
        connectionRequired = true;
        controls.capacity.clear();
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

    private void updateControls() { controls.enable(!busy && !connectionRequired, !busy, !connectionRequired && pending.saving()); view.welcome.setBusy(busy); }
    void busy(boolean busy) {
        this.busy = busy;
        updateControls();
        view.updateDayEntries(controls.add.isEnabled());
    }

    void message(String message) { view.status.setText(message); }
}
