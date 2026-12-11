package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.*;
import org.junit.Test;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class PendingWorklogTest {
    @Test
    public void previewsMoveAtDestinationWhileKeepingTheConfirmedReport() {
        var day = LocalDate.of(2026, 12, 7);
        var at = day.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
        var original = new WorklogEntry("100", at, new WorklogDuration(1800));
        var target = new WorklogInterval(at.plusDays(1), new WorklogDuration(3600));
        var report = new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(original))));
        var pending = new PendingWorklog("DEMO-1", original, target, _ -> {});
        var preview = pending.preview(report, WorklogPeriod.current(WorklogPeriod.Mode.WEEK, day));
        var marker = preview.issues().getFirst().entries().getFirst();
        assertEquals(PendingWorklog.MARKER, marker.id());
        assertEquals(target.start(), marker.started());
        assertTrue(pending.affects("DEMO-1", day));
        assertTrue(pending.affects("DEMO-1", day.plusDays(1)));
        assertEquals(List.of(original), report.issues().getFirst().entries());
    }
}
