package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogInterval;
import java.time.LocalTime;
import java.util.function.Consumer;

final class TimesheetTimelineEdits {
    private TimesheetTimelineEdits() {}

    static void range(TimelineLayout.Range range, WorklogEdits edits) {
        var day = range.day();
        var from = day.atStartOfDay().plusMinutes(range.from()).toLocalTime();
        String until = range.until() == TimelineLayout.MINUTES_PER_DAY ? "24:00"
                : day.atStartOfDay().plusMinutes(range.until()).toLocalTime().toString();
        edits.logTime(new DayEntriesPanel.Selection("", day), null, from, until, null);
    }

    static void edit(TimelineLayout.Edit edit, WorklogEdits edits, Consumer<String> error) {
        WorklogInterval proposed;
        try {
            proposed = edit.interval();
        } catch (IllegalArgumentException ex) {
            error.accept(ex.getMessage());
            return;
        }
        var original = edit.slot().entry();
        if (!original.started().isEqual(proposed.start()) || !original.duration().equals(proposed.duration())) {
            edits.logTime(new DayEntriesPanel.Selection(edit.slot().issue().key(), edit.range().day()), original,
                    LocalTime.NOON, null, proposed);
        }
    }
}
