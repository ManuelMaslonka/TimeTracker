package com.maslonka.jiraworklog.domain;

import org.junit.Test;

import java.time.LocalDate;

public class WorklogIntervalTest {
    @Test
    public void rejectsZeroDuration() {
        org.junit.Assert.assertThrows(IllegalArgumentException.class, () -> new WorklogInterval(
                java.time.OffsetDateTime.parse("2026-11-30T12:00:00+01:00"), new WorklogDuration(0)));
    }

    @Test
    public void resolvesOvernightAndClockChanges() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var beforeMidnight = WorklogInterval.resolve(monday.atTime(23, 45), null);
        var overnight = WorklogInterval.until(beforeMidnight, java.time.LocalTime.of(0, 30));
        assert overnight.duration().seconds() == 2700;
        var springDay = LocalDate.of(2026, 3, 29);
        var beforeJump = WorklogInterval.resolve(springDay.atTime(1, 30), null);
        assert WorklogInterval.until(beforeJump, java.time.LocalTime.of(3, 30)).duration().seconds() == 3600;
        var overlapDay = LocalDate.of(2026, 10, 25);
        var earlierOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+02:00");
        assert WorklogInterval.resolve(overlapDay.atTime(2, 30), earlierOffset).equals(earlierOffset);
        var laterOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+01:00");
        assert WorklogInterval.resolve(overlapDay.atTime(2, 30), laterOffset).equals(laterOffset);
        boolean nonPositiveInterval = false;
        try {
            WorklogInterval.until(beforeMidnight, monday.atTime(23, 45));
        } catch (IllegalArgumentException _) {
            nonPositiveInterval = true;
        }
        assert nonPositiveInterval;
        try {
            WorklogInterval.resolve(springDay.atTime(2, 15), null);
            throw new AssertionError("Miestny čas počas preskočenej hodiny prešiel");
        } catch (IllegalArgumentException expected) {
                assert expected.getMessage().contains("clock change");
        }
    }
}
