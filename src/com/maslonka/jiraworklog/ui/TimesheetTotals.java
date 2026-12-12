package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorkCapacity;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetTotals {
    private TimesheetTotals() {}

    static WorkCapacity.Balance forPeriod(WorklogPeriod period, WorklogReport report) {
        String country = WorkCapacitySettings.country();
        var holidays = period.start().datesUntil(period.end()).filter(day -> HolidayLabels.dayOff(country, day))
                .collect(Collectors.toSet());
        return new WorkCapacity(WorkCapacitySettings.dailyMinutes(), holidays).balance(period, report, DaysOffStorage.load());
    }

    static WorkCapacity.Balance forDay(LocalDate day, long logged) {
        var holidays = HolidayLabels.dayOff(WorkCapacitySettings.country(), day) ? Set.of(day) : Set.<LocalDate>of();
        return new WorkCapacity(WorkCapacitySettings.dailyMinutes(), holidays).day(day, logged, DaysOffStorage.load());
    }

    static String duration(long seconds) { return seconds == 0 ? "0h" : new WorklogDuration(seconds).exact(); }

    static String breakdown(WorkCapacity.Balance balance) {
        if (balance.credited() == 0) return "";
        return MessageFormat.format(text("capacity.breakdown"), duration(balance.logged()), duration(balance.credited()));
    }
}
