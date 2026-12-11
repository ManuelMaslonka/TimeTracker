package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.*;
import org.junit.Test;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class TimesheetPendingPreviewTest {
    @Test
    public void keepsLaterWorklogsVisibleWhenFirstWriteFails() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var day = LocalDate.of(2026, 12, 7);
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, day);
            var table = new WorklogTable(period, (_, _) -> {});
            var queue = new TimesheetPendingPreview(table, (report, _) -> table.showReport(report));
            var first = write(day, 9);
            var second = write(day, 10);
            queue.enqueue(first, period);
            queue.enqueue(second, period);
            assertSame(first, queue.next());
            assertEquals(2, table.entriesFor("DEMO-1", day).size());
            queue.complete(null, period, false);
            assertSame(second, queue.next());
            assertEquals(second.change().target().start(), table.entriesFor("DEMO-1", day).getFirst().started());
            queue.complete(new WorklogReport(List.of()), period, false);
            assertFalse(queue.saving());
            assertTrue(table.entriesFor("DEMO-1", day).isEmpty());
        });
    }

    private static TimesheetPendingPreview.Write write(LocalDate day, int hour) {
        var time = day.atTime(hour, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
        var interval = new WorklogInterval(time, new WorklogDuration(1800));
        return new TimesheetPendingPreview.Write("jira", new PendingWorklog("DEMO-1", null, interval, _ -> {}), "");
    }
}
