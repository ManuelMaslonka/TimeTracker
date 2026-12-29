package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import com.intellij.ui.components.JBScrollPane;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.SwingUtilities;
import java.awt.Point;
import java.util.function.Consumer;

final class WorklogTimeline extends JBScrollPane {
    private final TimelineCanvas canvas;
    private transient WorklogPeriod displayedPeriod;

    WorklogTimeline(Consumer<DayEntriesPanel.Selection> openDay, Consumer<TimelineLayout.Range> logRange,
                    Consumer<TimelineLayout.Edit> editRange, Consumer<WorklogReport.Issue> openIssue) {
        canvas = new TimelineCanvas(openDay, logRange, editRange, openIssue);
        setBorder(Look.roundLine());
        var zone = new javax.swing.JLabel(java.time.format.DateTimeFormatter.ofPattern("O")
                .format(java.time.ZonedDateTime.now(WorklogPeriod.ZONE)), javax.swing.SwingConstants.CENTER);
        zone.setFont(Look.small(zone.getFont()));
        zone.setForeground(Look.MUTED);
        zone.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, TimelineColors.GRID));
        zone.setToolTipText(WorklogPeriod.ZONE.getId());
        zone.setBackground(TimelineColors.PANEL);
        zone.setOpaque(true);
        setCorner(UPPER_LEFT_CORNER, zone);
        setViewportView(canvas.days);
        setColumnHeaderView(canvas.header);
        setRowHeaderView(canvas.hours);
        getVerticalScrollBar().setUnitIncrement(canvas.hourHeight / 2);
        getHorizontalScrollBar().setUnitIncrement(canvas.dayWidth / 2);
        getAccessibleContext().setAccessibleName(text("timesheet.timeline"));
        TimelineClock.install(this, canvas);
    }

    void bindSelection(DayEntriesPanel details) {
        canvas.selectedDay = details::selection;
        details.addPropertyChangeListener("selection", _ -> canvas.days.repaint());
    }

    void onOpenDayOff(Consumer<java.time.LocalDate> open) { canvas.openDayOff = open; }

    void refreshHolidayHeaders() { canvas.refreshHolidayHeaders(); }

    void showReport(WorklogPeriod period, WorklogReport report) {
        Point previous = getViewport().getViewPosition();
        boolean newPeriod = !period.equals(displayedPeriod);
        displayedPeriod = period;
        canvas.show(period, report);
        getViewport().setViewPosition(previous);
        revalidate();
        repaint();
        if (newPeriod) {
            SwingUtilities.invokeLater(() -> {
                if (period.equals(displayedPeriod)) {
                    getViewport().setViewPosition(new Point(0, 8 * canvas.hourHeight));
                }
            });
        }
    }
}
