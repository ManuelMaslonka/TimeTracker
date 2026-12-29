package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

final class TimesheetDisplay {
    private final TimesheetView view;
    private final TimesheetControls controls;
    private boolean connectionRequired;
    private boolean busy;
    private WorklogPeriod displayedPeriod;
    private WorklogReport visible;
    private java.time.LocalDate overviewDate;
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
        view.table.setFullReport(report);
        if (!period.equals(displayedPeriod)) overviewDate = period.start();
        displayedPeriod = period;
        controls.filters.update(report);
        filter();
        view.updateDayEntries(controls.add.isEnabled());
    }

    void filter() {
        if (displayedPeriod == null || !controls.capacity.isVisible()) return;
        visible = controls.filters.filter(view.table.report());
        view.table.showFiltered(visible);
        view.count.setText(WorklogPeriod.ZONE.getId() + "  ·  "
                + DayEntriesPanel.entries(visible.issues().stream().mapToInt(issue -> issue.entries().size()).sum()));
        view.timeline.showReport(displayedPeriod, visible);
        if (displayedPeriod.mode() == WorklogPeriod.Mode.MONTH) view.month.showReport(displayedPeriod, visible);
        var selected = view.details.selection();
        if (selected != null && WorklogReportRows.issueForKey(visible, selected.key()) == null) view.details.clear();
        showOverview();
    }

    void selectDate(java.time.LocalDate date) {
        overviewDate = date;
        view.details.clear();
        controls.capacity.details.setSelected(true);
        showOverview();
    }

    void showOverview() {
        if (displayedPeriod == null || visible == null || !controls.capacity.isVisible()
                || !controls.capacity.details.isSelected() || view.details.selection() != null) return;
        view.details.overview(overviewDate, visible, controls.add.isEnabled());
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
        boolean monthly = mode == TimesheetViewMode.TABLE && controls.mode.getSelectedItem() == WorklogPeriod.Mode.MONTH;
        controls.monthlyTable.setVisible(monthly && !connectionRequired);
        String card = monthly && !controls.monthlyTable.isSelected() ? "MONTH" : mode.name();
        view.layout.show(view.cards, connectionRequired ? TimesheetView.CONNECTION : card);
    }

    private void updateControls() { controls.enable(!busy && !connectionRequired, !busy, !connectionRequired && pending.saving()); view.welcome.setBusy(busy); }
    void busy(boolean busy) {
        this.busy = busy;
        updateControls();
        view.updateDayEntries(controls.add.isEnabled());
        showOverview();
    }

    void message(String message) { view.status.setText(message); }
}
