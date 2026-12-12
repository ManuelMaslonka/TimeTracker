package com.maslonka.jiraworklog.domain;

import java.time.LocalDate;
import java.util.Objects;

public record DayOff(LocalDate date, Kind kind, Length length, int customMinutes) {
    public DayOff {
        Objects.requireNonNull(date);
        Objects.requireNonNull(kind);
        Objects.requireNonNull(length);
        if (length == Length.CUSTOM && (customMinutes < 1 || customMinutes > 1440)) {
            throw new IllegalArgumentException("Invalid time off duration");
        }
    }

    public int minutes(int dailyMinutes) {
        return switch (length) {
            case FULL -> dailyMinutes;
            case HALF -> (dailyMinutes + 1) / 2;
            case CUSTOM -> customMinutes;
        };
    }

    public enum Kind { VACATION, MEDICAL, HOLIDAY }
    public enum Length { FULL, HALF, CUSTOM }
}
