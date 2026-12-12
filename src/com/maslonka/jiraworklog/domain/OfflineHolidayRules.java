package com.maslonka.jiraworklog.domain;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Map;

public final class OfflineHolidayRules {
    private static final Map<MonthDay, String> FIXED = Map.of(
            MonthDay.of(1, 1), "republic", MonthDay.of(1, 6), "epiphany",
            MonthDay.of(5, 1), "labour", MonthDay.of(7, 5), "cyril",
            MonthDay.of(8, 29), "uprising", MonthDay.of(11, 1), "saints",
            MonthDay.of(12, 24), "christmas.eve", MonthDay.of(12, 25), "christmas.day",
            MonthDay.of(12, 26), "christmas.second");

    private OfflineHolidayRules() {}

    // Act 241/1993, § 2 and § 4b. Calendar coverage starts in 2026.
    public static String holidayKey(String country, LocalDate date) {
        int year = date.getYear();
        if (!"SK".equals(country) || year < 2026) return null;
        var day = MonthDay.from(date);
        String fixed = FIXED.get(day);
        if (fixed != null) return fixed;
        if (year != 2026 && day.equals(MonthDay.of(5, 8))) return "victory";
        if (year != 2026 && day.equals(MonthDay.of(9, 15))) return "lady";
        if (date.getMonthValue() < 3 || date.getMonthValue() > 4) return null;
        var easter = GregorianEaster.sunday(year);
        if (date.equals(easter.minusDays(2))) return "good.friday";
        if (date.equals(easter.plusDays(1))) return "easter.monday";
        return null;
    }
}
