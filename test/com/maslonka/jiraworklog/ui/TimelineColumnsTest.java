package com.maslonka.jiraworklog.ui;

import org.junit.Test;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.awt.Point;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class TimelineColumnsTest {
    @Test
    public void monthHeaderAndGridUseTheSameDayBoundariesAtDifferentViewportWidths() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var header = new TimelineColumns(155);
            var grid = new TimelineColumns(155);
            for (int day = 0; day < 31; day++) {
                header.add(new JPanel());
                grid.add(new JPanel());
            }
            header.setSize(4780, 48);
            grid.setSize(4805, 1584);
            header.doLayout();
            grid.doLayout();
            for (int day : new int[]{0, 13, 30}) {
                assertEquals(day * 155, header.getComponent(day).getX());
                assertEquals(grid.getComponent(day).getX(), header.getComponent(day).getX());
                assertEquals(grid.getComponent(day).getWidth(), header.getComponent(day).getWidth());
            }
        });
    }

    @Test
    public void wideWeekFillsGridAndMatchesHeaderAndDragTargets() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var grid = new TimelineColumns(155);
            var header = new TimelineColumns(155, grid);
            for (int i = 0; i < 7; i++) {
                grid.add(new JPanel());
                header.add(new JPanel());
            }
            grid.setSize(1500, 1584);
            header.setSize(1515, 64);
            grid.doLayout();
            header.doLayout();
            for (int x = 0; x < grid.getWidth(); x++) {
                int index = x * 7 / grid.getWidth();
                assertEquals(grid.getComponent(index), grid.getComponentAt(x, 1));
                assertEquals(header.getComponent(index), header.getComponentAt(x, 1));
            }
        });
    }

    @Test
    public void monthHeaderFollowsTheGridWhenScrolled() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var timeline = new WorklogTimeline(_ -> {}, _ -> {}, _ -> {}, _ -> {});
            var period = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.of(2026, 12, 1));
            timeline.showReport(period, new WorklogReport(List.of()));
            timeline.setSize(900, 600);
            timeline.doLayout();
            timeline.getViewport().doLayout();
            timeline.getColumnHeader().doLayout();
            timeline.getViewport().setViewPosition(new Point(2100, 0));
            assertEquals(timeline.getViewport().getViewPosition().x, timeline.getColumnHeader().getViewPosition().x);
        });
    }

    @Test
    public void timeOffHasAnIconIndependentOfItsText() {
        var marker = new WorklogDayMarker("Holiday", "Vacation · Half day");
        assertNotNull(marker.icon());
        assertEquals("Holiday · Vacation · Half day", marker.text());
    }
}
