package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class WorklogDaySelection {
    private final WorklogTable table;
    private final DayEntriesPanel details;
    private final BooleanSupplier enabled;
    private final BiConsumer<DayEntriesPanel.Selection, WorklogEntry> logTime;
    private Consumer<WorklogReport.Issue> openIssue = _ -> {};

    WorklogDaySelection(WorklogTable table, DayEntriesPanel details, BooleanSupplier enabled,
                        BiConsumer<DayEntriesPanel.Selection, WorklogEntry> logTime) {
        this.table = table;
        this.details = details;
        this.enabled = enabled;
        this.logTime = logTime;
    }

    void onOpenIssue(Consumer<WorklogReport.Issue> openIssue) { this.openIssue = openIssue; }
    void openDay(int row, int column) {
        var issue = table.issueAt(row);
        if (issue == null) return;
        if (column == 0) { openIssue(issue); return; }
        if (!enabled.getAsBoolean() || !table.isWorklogCell(row, column)) return;
        var selection = new DayEntriesPanel.Selection(issue.key(), table.day(column));
        var entries = table.entriesFor(selection.key(), selection.day());
        if (entries.isEmpty()) {
            details.display(selection, entries, true);
            logTime.accept(selection, null);
        } else openTimelineDay(selection);
    }

    void openIssue(WorklogReport.Issue issue) {
        if (issue == null) return;
        details.clear();
        openIssue.accept(issue);
    }

    void openTimelineDay(DayEntriesPanel.Selection selection) {
        if (!enabled.getAsBoolean()) return;
        if (selection.equals(details.selection())) details.clear();
        else details.display(selection, table.entriesFor(selection.key(), selection.day()), true);
    }

}
