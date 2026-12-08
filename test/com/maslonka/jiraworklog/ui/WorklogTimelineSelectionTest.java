package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorklogTimelineSelectionTest {
    @Test
    public void selectsAndSnapsTimelineRanges() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocalDate monday = LocalDate.of(2026, 11, 30);
            var dragged = new ArrayList<TimelineLayout.Range>();
            var interactiveTimeline = new WorklogTimeline(_ -> {}, dragged::add, _ -> {}, _ -> {});
            var week = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday);
            interactiveTimeline.showReport(week, new WorklogReport(List.of()));
            var days = (JPanel) interactiveTimeline.getViewport().getView();
            var thursday = days.getComponent(3);
            int hour = days.getPreferredSize().height / 24;
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_PRESSED, 1, 0,
                    8, 18 * hour, 1, false, MouseEvent.BUTTON1));
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_DRAGGED, 2,
                    MouseEvent.BUTTON1_DOWN_MASK, 8, 20 * hour, 0, false));
            assertTrue(dragged.isEmpty());
            thursday.dispatchEvent(new MouseEvent(thursday, MouseEvent.MOUSE_RELEASED, 3, 0,
                    8, 20 * hour, 1, false, MouseEvent.BUTTON1));
            assertEquals(List.of(new TimelineLayout.Range(monday.plusDays(3), 1080, 1200)), dragged);
            assertEquals(new TimelineLayout.Range(monday, 1080, 1170), TimelineLayout.snapRange(monday, 1172, 1082));
            assertEquals(1440, TimelineLayout.snapRange(monday, 1426, 1480).until());
            assertEquals(new TimelineLayout.Range(monday, 0, 15), TimelineLayout.snapRange(monday, -30, -10));
        });
    }

    @Test
    public void clampsDraggedTimelineRangeAtDayBoundaries() {
        LocalDate day = LocalDate.of(2026, 11, 30);
        assertEquals(new TimelineLayout.Range(day, 0, 15),
                TimelineLayout.snapRange(day, Integer.MIN_VALUE, Integer.MIN_VALUE));
        assertEquals(new TimelineLayout.Range(day, TimelineLayout.MINUTES_PER_DAY - 15,
                        TimelineLayout.MINUTES_PER_DAY),
                TimelineLayout.snapRange(day, Integer.MAX_VALUE, Integer.MAX_VALUE));
    }
}
