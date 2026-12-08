package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.function.Consumer;

final class TimelineCanvas {
    final int dayWidth = JBUI.scale(155);
    final int hourHeight = JBUI.scale(66);
    final JPanel days = new JPanel(new GridLayout(1, 0));
    final JPanel header = new JPanel(new GridLayout(1, 0));
    final JPanel hours = new TimelineHourLabels(hourHeight);
    final Consumer<DayEntriesPanel.Selection> openDay;
    final Consumer<TimelineLayout.Range> logRange;
    final Consumer<TimelineLayout.Edit> editRange;
    final Consumer<WorklogReport.Issue> openIssue;
    TimelineLayout.Edit editPreview;
    WorklogPeriod displayedPeriod;
    private final TimelineDayHeader dayHeader = new TimelineDayHeader();

    TimelineCanvas(Consumer<DayEntriesPanel.Selection> openDay, Consumer<TimelineLayout.Range> logRange,
                   Consumer<TimelineLayout.Edit> editRange, Consumer<WorklogReport.Issue> openIssue) {
        this.openDay = openDay;
        this.logRange = logRange;
        this.editRange = editRange;
        this.openIssue = openIssue;
    }

    void show(WorklogPeriod period, WorklogReport report) {
        editPreview = null;
        days.removeAll();
        header.removeAll();
        displayedPeriod = period;
        var dates = period.start().datesUntil(period.end()).toList();
        for (LocalDate day : dates) {
            header.add(dayHeader.create(day, report, header.getBackground()));
            days.add(new TimelineDayColumn(day, TimelineLayout.blocks(report, day), this));
        }
        int height = 24 * hourHeight;
        days.setPreferredSize(new Dimension(dayWidth * dates.size(), height));
        header.setPreferredSize(new Dimension(dayWidth * dates.size(), JBUI.scale(48)));
        hours.setPreferredSize(new Dimension(JBUI.scale(48), height));
        hours.repaint();
    }
}
