package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import javax.swing.*;
import java.awt.CardLayout;

final class TimesheetView {
    static final String CONNECTION = "CONNECTION";
    final CardLayout layout = new CardLayout();
    final JPanel cards = new JPanel(layout);
    final JBLabel status = new JBLabel(" ");
    final JBLabel count = new JBLabel(WorklogPeriod.ZONE.getId());
    final WorklogTable table;
    final WorklogTimeline timeline;
    final MonthCalendar month;
    final DayEntriesPanel details;
    final ConnectionWelcome welcome;

    @SuppressWarnings("Convert2MethodRef") // The session initializes its actions after this view.
    TimesheetView(TimesheetSession session) {
        table = new WorklogTable(TimesheetPeriod.initial(), (row, column) -> session.selection.openDay(row, column));
        timeline = new WorklogTimeline(day -> session.selection.openTimelineDay(day),
                range -> session.entryActions.range(range), edit -> session.entryActions.edit(edit), issue -> session.selection.openIssue(issue));
        WorklogDayHeaderInput.bindTable(table, session::editDayOff);
        timeline.onOpenDayOff(session::editDayOff);
        details = new DayEntriesPanel((day, entry) -> session.entryActions.log(day, entry),
                (day, entry) -> session.entryActions.delete(day, entry), key -> session.selection.openIssue(table.issueForKey(key)));
        details.issue = table::issueForKey;
        month = new MonthCalendar(date -> session.display.selectDate(date));
        timeline.bindSelection(details);
        welcome = new ConnectionWelcome(session::openConnection);
        var scroll = new JBScrollPane(table);
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent event) {
                WorklogTableSetup.sizeColumns(table);
            }
        });
        scroll.getVerticalScrollBar().addAdjustmentListener(_ -> table.clearHover());
        scroll.getHorizontalScrollBar().addAdjustmentListener(_ -> table.clearHover());
        cards.setBackground(TimelineColors.SURFACE);
        cards.setBorder(JBUI.Borders.empty(0, 14));
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, TimelineColors.GRID));
        scroll.getViewport().setBackground(TimelineColors.SURFACE);
        var days = new JBScrollPane(month);
        days.setBorder(BorderFactory.createLineBorder(TimelineColors.GRID));
        cards.add(new NotedView(scroll, "table.hint"), TimesheetViewMode.TABLE.name());
        cards.add(new NotedView(timeline, "timeline.hint"), TimesheetViewMode.TIMELINE.name());
        cards.add(welcome, CONNECTION);
        cards.add(new NotedView(days, "month.hint"), "MONTH");
    }
    void updateDayEntries(boolean canChange) {
        var day = details.selection();
        if (day != null) details.display(day, table.entriesFor(day.key(), day.day()), canChange);
    }
}
