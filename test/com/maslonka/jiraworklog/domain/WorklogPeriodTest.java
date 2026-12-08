package com.maslonka.jiraworklog.domain;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertTrue;

import java.time.LocalDate;

public class WorklogPeriodTest {
    @Test
    public void navigatesCalendarAndCustomPeriods() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var week = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday.plusDays(3));
        assertTrue(week.start().equals(monday) && week.days() == 7);
        var tuesday = new WorklogPeriod(monday.plusDays(1), 0, WorklogPeriod.Mode.WEEK);
        assertTrue(tuesday.days() == 7 && tuesday.end().minusDays(1).equals(monday.plusDays(7)));
        assertEquals(tuesday.end(), tuesday.move(1).start());
        var february = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.of(2028, 2, 20));
        assertTrue(february.start().equals(LocalDate.of(2028, 2, 1)) && february.days() == 29);
        var customMonth = new WorklogPeriod(LocalDate.of(2026, 1, 31), 0, WorklogPeriod.Mode.MONTH);
        assertEquals(LocalDate.of(2026, 2, 28), customMonth.end());
        assertEquals(customMonth.end(), customMonth.move(1).start());
        assertEquals(LocalDate.of(2026, 3, 31), customMonth.move(1).end());
    }
}
