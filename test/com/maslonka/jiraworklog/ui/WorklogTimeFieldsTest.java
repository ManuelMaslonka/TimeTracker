package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class WorklogTimeFieldsTest {
    @Test
    public void movesAndResizesWorklogsAndValidatesTimeFields() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocalDate monday = LocalDate.of(2026, 11, 30);
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var night = new WorklogEntry("400", start.plusHours(14).plusMinutes(30), WorklogDuration.parse("1h"));
            var report = new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(first, night))));
            var mondayBlocks = TimelineLayout.blocks(report, monday);
            assertEquals(new TimelineLayout.Range(monday, 1080, 1200), TimelineLayout.snapRange(monday, 1079, 1199));
            var moved = TimelineLayout.move(mondayBlocks.getFirst().slot(), monday.plusDays(2), 17);
            assertEquals(555, moved.range().from());
            assertEquals(monday.plusDays(2), moved.interval().start().toLocalDate());
            assertEquals(1800, moved.interval().duration().seconds());
            assertEquals(0, TimelineLayout.move(mondayBlocks.getFirst().slot(), monday.plusDays(2), -1000)
                    .range().from());
            var resized = TimelineLayout.resize(mondayBlocks.getFirst().slot(), 601);
            assertEquals(600, resized.range().until());
            assertEquals(3600, resized.interval().duration().seconds());
            var resizeToDayEnd = TimelineLayout.resize(mondayBlocks.getLast().slot(), 2000);
            assertEquals(TimelineLayout.MINUTES_PER_DAY, resizeToDayEnd.range().until());
            assertEquals(1800, resizeToDayEnd.interval().duration().seconds());
            var moveDraft = new WorklogTimeFields(monday.plusDays(2), first,
                    java.time.LocalTime.NOON, null, moved.interval());
            assertNull(moveDraft.validateFields());
            assertEquals(moved.interval(), moveDraft.interval());

            var time = new WorklogTimeFields(monday, null, java.time.LocalTime.of(18, 0), "20:00", null);
            assertNull(time.validateFields());
            assertEquals(java.time.LocalTime.of(18, 0), time.interval().start().toLocalTime());
            assertEquals(7200, time.interval().duration().seconds());
            var fullDay = new WorklogTimeFields(monday, null, java.time.LocalTime.MIDNIGHT, "24:00", null);
            assertEquals(86400, fullDay.interval().duration().seconds());

            var invalidTime = new WorklogTimeFields(monday, null, java.time.LocalTime.NOON, null, null);
            assertNotNull(invalidTime.validateFields());
        });
    }
}
