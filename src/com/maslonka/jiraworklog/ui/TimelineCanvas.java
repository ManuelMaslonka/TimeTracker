package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.function.Consumer;

final class TimelineCanvas {
    final int dayWidth = JBUI.scale(91);
    final int hourHeight = JBUI.scale(48);
    final JPanel days = new TimelineColumns(dayWidth);
    final JPanel header = new TimelineColumns(dayWidth, days);
    final JPanel hours = new TimelineHourLabels(hourHeight);
    final Consumer<DayEntriesPanel.Selection> openDay;
    final Consumer<TimelineLayout.Range> logRange;
    final Consumer<TimelineLayout.Edit> editRange;
    final Consumer<WorklogReport.Issue> openIssue;
    java.util.function.Supplier<DayEntriesPanel.Selection> selectedDay = () -> null;
    Consumer<LocalDate> openDayOff = day -> {};
    java.time.ZonedDateTime now;
    TimelineLayout.Edit editPreview;
    WorklogPeriod displayedPeriod;
    private WorklogReport displayedReport;

    TimelineCanvas(Consumer<DayEntriesPanel.Selection> openDay, Consumer<TimelineLayout.Range> logRange,
                   Consumer<TimelineLayout.Edit> editRange, Consumer<WorklogReport.Issue> openIssue) {
        this.openDay = openDay;
        this.logRange = logRange;
        this.editRange = editRange;
        this.openIssue = openIssue;
    }

    void paintNow(JPanel column, java.awt.Graphics graphics, LocalDate day) {
        if (now == null || displayedPeriod == null) return;
        LocalDate today = now.toLocalDate();
        if (!today.isBefore(displayedPeriod.start()) && today.isBefore(displayedPeriod.end())) {
            TimelineColumnPaint.now(column, graphics, hourHeight, day, now);
        }
    }

    void refreshHolidayHeaders() {
        if (displayedPeriod == null) return;
        for (int i = 0; i < header.getComponentCount(); i++) {
            LocalDate day = displayedPeriod.start().plusDays(i);
            ((TimelineDayHeader) header.getComponent(i)).show(displayedReport.total(day).seconds());
            ((TimelineDayColumn) days.getComponent(i)).shade();
        }
    }

    void show(WorklogPeriod period, WorklogReport report) {
        editPreview = null;
        days.removeAll();
        header.removeAll();
        displayedPeriod = period;
        displayedReport = report;
        var dates = period.start().datesUntil(period.end()).toList();
        for (LocalDate day : dates) {
            var heading = new TimelineDayHeader(day, report.total(day).seconds());
            WorklogDayHeaderInput.bindTimeline(heading, () -> openDayOff.accept(day));
            header.add(heading);
            days.add(new TimelineDayColumn(day, TimelineLayout.blocks(report, day), this));
        }
        int height = 24 * hourHeight;
        days.setPreferredSize(new Dimension(dayWidth * dates.size(), height));
        header.setPreferredSize(new Dimension(dayWidth * dates.size(), JBUI.scale(72)));
        hours.setPreferredSize(new Dimension(JBUI.scale(58), height));
        hours.repaint();
    }
}
