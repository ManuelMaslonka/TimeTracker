package com.maslonka.jiraworklog.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.List;

public record WorkCapacity(int dailyMinutes, Set<LocalDate> holidays) {
    public WorkCapacity {
        if (dailyMinutes < 0 || dailyMinutes > 24 * 60) throw new IllegalArgumentException("Invalid daily minutes");
        holidays = Set.copyOf(holidays);
    }

    public Balance balance(WorklogPeriod period, WorklogReport report) {
        return balance(period, report, List.of());
    }

    public Balance balance(WorklogPeriod period, WorklogReport report, List<DayOff> daysOff) {
        long target = 0;
        long logged = 0;
        long credited = 0;
        for (LocalDate day = period.start(); day.isBefore(period.end()); day = day.plusDays(1)) {
            var dayBalance = day(day, report.total(day).seconds(), daysOff);
            target += dayBalance.target();
            logged += dayBalance.logged();
            credited += dayBalance.credited();
        }
        return new Balance(logged, target, credited);
    }

    public Balance day(LocalDate date, long logged, List<DayOff> daysOff) {
        long target = isWorkingDay(date) ? dailyMinutes : 0;
        long credited = 0;
        for (var entry : daysOff) {
            if (!entry.date().equals(date)) continue;
            if (entry.kind() == DayOff.Kind.HOLIDAY) target = Math.max(0, target - entry.minutes(dailyMinutes));
            else credited += entry.minutes(dailyMinutes);
        }
        return new Balance(logged, target * 60, Math.min(target, credited) * 60);
    }

    private boolean isWorkingDay(LocalDate day) {
        return day.getDayOfWeek().getValue() < DayOfWeek.SATURDAY.getValue() && !holidays.contains(day);
    }

    public record Balance(long logged, long target, long credited) {
        public long accounted() { return logged + credited; }
        public long difference() { return target - accounted(); }
    }
}
