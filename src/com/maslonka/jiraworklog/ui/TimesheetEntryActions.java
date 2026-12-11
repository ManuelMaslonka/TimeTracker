package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import java.time.LocalTime;

import static com.maslonka.jiraworklog.ui.TimesheetPeriod.today;

final class TimesheetEntryActions {
    private final TimesheetView view;
    private final TimesheetControls controls;
    private final WorklogEdits edits;

    TimesheetEntryActions(TimesheetView view, TimesheetControls controls, WorklogEdits edits) {
        this.view = view;
        this.controls = controls;
        this.edits = edits;
    }

    void add() {
        if (controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE) {
            var day = view.details.selection();
            log(day == null ? new DayEntriesPanel.Selection("", today()) : day, null);
            return;
        }
        var issue = view.table.issueAt(view.table.getSelectedRow());
        int column = view.table.getSelectedColumn();
        var date = view.table.isDay(column) ? view.table.day(column) : today();
        log(new DayEntriesPanel.Selection(issue == null ? "" : issue.key(), date), null);
    }

    void forTask(String key) { if (controls.add.isEnabled()) log(new DayEntriesPanel.Selection(key, today()), null); }
    void log(DayEntriesPanel.Selection day, WorklogEntry entry) { if (controls.add.isEnabled() && (entry == null || !PendingWorklog.MARKER.equals(entry.id()))) edits.logTime(day, entry, LocalTime.NOON, null, null); }
    void delete(DayEntriesPanel.Selection day, WorklogEntry entry) { if (controls.add.isEnabled() && !PendingWorklog.MARKER.equals(entry.id())) edits.deleteEntry(day, entry); }
    void range(TimelineLayout.Range range) { if (controls.add.isEnabled()) TimesheetTimelineEdits.range(range, edits); }
    void edit(TimelineLayout.Edit edit) { if (controls.add.isEnabled()) TimesheetTimelineEdits.edit(edit, edits, view.status::setText); }
}
