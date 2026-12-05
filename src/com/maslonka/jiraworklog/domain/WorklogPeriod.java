package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public record WorklogPeriod(LocalDate anchor, int offset, Mode mode) {
    public static final ZoneId ZONE = ZoneId.of("Europe/Bratislava");

    public enum Mode {
        WEEK(text("week")), MONTH(text("month"));

        private final String label;

        Mode(String label) { this.label = label; }

        @Override public String toString() { return label; }
    }

    public static WorklogPeriod current(Mode mode, LocalDate today) {
        LocalDate anchor = mode == Mode.WEEK
                ? today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : today.withDayOfMonth(1);
        return new WorklogPeriod(anchor, 0, mode);
    }

    public WorklogPeriod move(int periods) { return new WorklogPeriod(anchor, offset + periods, mode); }
    public LocalDate start() { return boundary(offset); }
    public LocalDate end() { return boundary(offset + 1); }
    public int days() { return (int) ChronoUnit.DAYS.between(start(), end()); }

    private LocalDate boundary(int step) {
        return mode == Mode.WEEK ? anchor.plusWeeks(step) : anchor.plusMonths(step);
    }
}
