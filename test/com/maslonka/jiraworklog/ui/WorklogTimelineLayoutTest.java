package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorklogTimelineLayoutTest {
    @Test
    public void laysOutOverlappingAndOvernightWorklogs() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocalDate monday = LocalDate.of(2026, 11, 30);
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var second = new WorklogEntry("200", start.plusHours(2), WorklogDuration.parse("1h"));
            var overlap = new WorklogEntry("300", start.plusMinutes(15), WorklogDuration.parse("1h"));
            var night = new WorklogEntry("400", start.plusHours(14).plusMinutes(30), WorklogDuration.parse("1h"));
            var report = new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(first, overlap, second, night))));
            var mondayBlocks = TimelineLayout.blocks(report, monday);
            assertEquals(4, mondayBlocks.size());
            assertTrue(mondayBlocks.get(0).lane() == 0 && mondayBlocks.get(1).lane() == 1);
            assertTrue(mondayBlocks.get(0).lanes() == 2 && mondayBlocks.get(2).lanes() == 1);
            assertEquals(TimelineLayout.MINUTES_PER_DAY, mondayBlocks.getLast().slot().until());
            var tuesdayBlocks = TimelineLayout.blocks(report, monday.plusDays(1));
            assertEquals(1, tuesdayBlocks.size());
            assertTrue(tuesdayBlocks.getFirst().slot().from() == 0 && tuesdayBlocks.getFirst().slot().until() == 30);
            assertEquals(monday, tuesdayBlocks.getFirst().slot().entry().day());
            var zeroDuration = new WorklogEntry("500", start, new WorklogDuration(0));
            assertTrue(TimelineLayout.blocks(new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(zeroDuration)))), monday).isEmpty());
            var lastMinute = new WorklogEntry("600",
                    monday.atTime(23, 59).atZone(WorklogPeriod.ZONE).toOffsetDateTime(),
                    WorklogDuration.parse("30m"));
            var clipped = TimelineLayout.blocks(new WorklogReport(List.of(new WorklogReport.Issue(
                    "DEMO-1", "Demo", List.of(lastMinute)))), monday);
            assertEquals(TimelineLayout.MINUTES_PER_DAY, clipped.getFirst().slot().until());
            var timeline = new WorklogTimeline(_ -> {}, _ -> {}, _ -> {}, _ -> {});
            var month = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, monday);
            timeline.showReport(month, report);
            assertEquals(month.days(), ((JPanel) timeline.getColumnHeader().getView()).getComponentCount());
        });
    }
}
