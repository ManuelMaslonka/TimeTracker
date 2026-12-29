package com.maslonka.jiraworklog.domain;

import org.junit.Test;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class WorkCapacityTest {
    @Test
    public void calculatesMonthlyCapacityAndIncludesWorkLoggedOnDaysOff() {
        var period = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.parse("2026-12-01"));
        var capacity = new WorkCapacity(480, Set.of(LocalDate.parse("2026-12-24"), LocalDate.parse("2026-12-25"),
                LocalDate.parse("2026-12-26")));
        var report = new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "", List.of(
                entry("2026-12-01T10:00+01:00", 128), entry("2026-12-25T10:00+01:00", 1),
                entry("2027-01-01T10:00+01:00", 4)))));

        var balance = capacity.balance(period, report);

        assertEquals(129 * 3600L, balance.logged());
        assertEquals(168 * 3600L, balance.target());
        assertEquals(39 * 3600L, balance.difference());
    }

    @Test
    public void creditsVacationAndMedicalLeaveWithoutExceedingDailyCapacity() {
        var monday = LocalDate.parse("2026-12-07");
        var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday);
        var capacity = new WorkCapacity(480, Set.of(monday.plusDays(3)));
        var leave = List.of(
                new DayOff(monday, DayOff.Kind.VACATION, DayOff.Length.HALF, 0),
                new DayOff(monday, DayOff.Kind.MEDICAL, DayOff.Length.CUSTOM, 90),
                new DayOff(monday.plusDays(1), DayOff.Kind.VACATION, DayOff.Length.FULL, 0),
                new DayOff(monday.plusDays(1), DayOff.Kind.MEDICAL, DayOff.Length.CUSTOM, 120),
                new DayOff(monday.plusDays(3), DayOff.Kind.VACATION, DayOff.Length.HALF, 0),
                new DayOff(monday.plusDays(5), DayOff.Kind.HOLIDAY, DayOff.Length.FULL, 0));
        var report = new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "", List.of(
                entry("2026-12-07T10:00+01:00", 2)))));

        var balance = capacity.balance(period, report, leave);
        assertEquals(32 * 3600L, balance.target());
        assertEquals(2 * 3600L, balance.logged());
        assertEquals(13 * 3600L + 30 * 60L, balance.credited());
        assertEquals(15 * 3600L + 30 * 60L, balance.accounted());
        assertEquals(16 * 3600L + 30 * 60L, balance.difference());
        assertEquals(8 * 3600L, capacity.day(monday.plusDays(1), 0, leave).accounted());
    }

    @Test
    public void capsCreditAfterPartialHolidayWithoutCappingLoggedHours() {
        var day = LocalDate.parse("2026-12-07");
        var leave = List.of(new DayOff(day, DayOff.Kind.VACATION, DayOff.Length.FULL, 0),
                new DayOff(day, DayOff.Kind.HOLIDAY, DayOff.Length.HALF, 0));
        var balance = new WorkCapacity(480, Set.of()).day(day, 6 * 3600, leave);
        assertEquals(4 * 3600, balance.target());
        assertEquals(4 * 3600, balance.credited());
        assertEquals(10 * 3600, balance.accounted());
    }

    private static WorklogEntry entry(String started, int hours) {
        return new WorklogEntry(started, OffsetDateTime.parse(started), new WorklogDuration(hours * 3600L));
    }
}
