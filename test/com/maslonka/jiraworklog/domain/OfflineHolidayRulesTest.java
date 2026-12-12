package com.maslonka.jiraworklog.domain;

import org.junit.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class OfflineHolidayRulesTest {
    @Test
    public void computesEasterAndRespectsYearSpecificExceptions() {
        assertEquals("good.friday", holiday("2026-04-03"));
        assertEquals("easter.monday", holiday("2027-03-29"));
        assertNull(holiday("2026-05-08"));
        assertNull(holiday("2026-09-15"));
        assertNull(holiday("2026-11-17"));
        assertEquals("victory", holiday("2027-05-08"));
        assertEquals("lady", holiday("2027-09-15"));
    }

    @Test
    public void subtractsHolidaysOnceAndIgnoresWeekendHolidaysInTheTarget() {
        var period = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.parse("2026-12-01"));
        var holidays = new java.util.HashSet<>(Set.of(LocalDate.parse("2026-12-24")));
        period.start().datesUntil(period.end()).filter(day -> OfflineHolidayRules.holidayKey("SK", day) != null)
                .forEach(holidays::add);
        var capacity = new WorkCapacity(480, holidays);
        assertEquals(168 * 3600L, capacity.balance(period, new WorklogReport(List.of())).target());
    }

    private static String holiday(String date) {
        return OfflineHolidayRules.holidayKey("SK", LocalDate.parse(date));
    }
}
