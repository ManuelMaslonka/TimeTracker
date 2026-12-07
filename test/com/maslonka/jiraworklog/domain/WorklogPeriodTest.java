package com.maslonka.jiraworklog.domain;

import org.junit.Test;

import java.time.LocalDate;

public class WorklogPeriodTest {
    @Test
    public void navigatesCalendarAndCustomPeriods() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var week = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday.plusDays(3));
        assert week.start().equals(monday) && week.days() == 7;
        var tuesday = new WorklogPeriod(monday.plusDays(1), 0, WorklogPeriod.Mode.WEEK);
        assert tuesday.days() == 7 && tuesday.end().minusDays(1).equals(monday.plusDays(7));
        assert tuesday.move(1).start().equals(tuesday.end());
        var february = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.of(2028, 2, 20));
        assert february.start().equals(LocalDate.of(2028, 2, 1)) && february.days() == 29;
        var customMonth = new WorklogPeriod(LocalDate.of(2026, 1, 31), 0, WorklogPeriod.Mode.MONTH);
        assert customMonth.end().equals(LocalDate.of(2026, 2, 28));
        assert customMonth.move(1).start().equals(customMonth.end());
        assert customMonth.move(1).end().equals(LocalDate.of(2026, 3, 31));
    }
}
