package com.maslonka.jiraworklog.domain;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertTrue;

import java.time.LocalDate;

public class WorklogIntervalTest {
    @Test
    public void rejectsZeroDuration() {
        var start = java.time.OffsetDateTime.parse("2026-11-30T12:00:00+01:00");
        var duration = new WorklogDuration(0);
        org.junit.Assert.assertThrows(IllegalArgumentException.class, () -> new WorklogInterval(start, duration));
    }

    @Test
    public void resolvesOvernightAndClockChanges() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var beforeMidnight = WorklogInterval.resolve(monday.atTime(23, 45), null);
        var overnight = WorklogInterval.until(beforeMidnight, java.time.LocalTime.of(0, 30));
        assertEquals(2700, overnight.duration().seconds());
        var springDay = LocalDate.of(2026, 3, 29);
        var beforeJump = WorklogInterval.resolve(springDay.atTime(1, 30), null);
        assertEquals(3600, WorklogInterval.until(beforeJump, java.time.LocalTime.of(3, 30)).duration().seconds());
        var overlapDay = LocalDate.of(2026, 10, 25);
        var earlierOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+02:00");
        assertEquals(earlierOffset, WorklogInterval.resolve(overlapDay.atTime(2, 30), earlierOffset));
        var laterOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+01:00");
        assertEquals(laterOffset, WorklogInterval.resolve(overlapDay.atTime(2, 30), laterOffset));
        boolean nonPositiveInterval = false;
        try {
            WorklogInterval.until(beforeMidnight, monday.atTime(23, 45));
        } catch (IllegalArgumentException _) {
            nonPositiveInterval = true;
        }
        assertTrue(nonPositiveInterval);
        try {
            WorklogInterval.resolve(springDay.atTime(2, 15), null);
            throw new AssertionError("Miestny čas počas preskočenej hodiny prešiel");
        } catch (IllegalArgumentException expected) {
                assertTrue(expected.getMessage().contains("clock change"));
        }
    }
}
