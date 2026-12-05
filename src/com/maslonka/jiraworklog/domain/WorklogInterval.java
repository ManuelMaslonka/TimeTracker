package com.maslonka.jiraworklog.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;

public record WorklogInterval(OffsetDateTime start, WorklogDuration duration) {
    public WorklogInterval {
        if (duration.seconds() <= 0) {
            throw new IllegalArgumentException("Čas musí byť kladný.");
        }
    }

    public static OffsetDateTime resolve(LocalDateTime local, OffsetDateTime existing) {
        if (existing != null && existing.atZoneSameInstant(WorklogPeriod.ZONE).toLocalDateTime().equals(local)) {
            return existing;
        }
        var offsets = WorklogPeriod.ZONE.getRules().getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new IllegalArgumentException("Tento čas v daný deň neexistuje pre zmenu času.");
        }
        return local.atOffset(offsets.getFirst());
    }

    public static WorklogInterval until(OffsetDateTime start, LocalTime endTime) {
        var localStart = start.atZoneSameInstant(WorklogPeriod.ZONE).toLocalDateTime();
        LocalDate endDay = endTime.isBefore(localStart.toLocalTime())
                ? localStart.toLocalDate().plusDays(1) : localStart.toLocalDate();
        return until(start, endDay.atTime(endTime));
    }

    public static WorklogInterval until(OffsetDateTime start, LocalDateTime endTime) {
        var end = resolve(endTime, null);
        long seconds = Duration.between(start, end).getSeconds();
        if (seconds <= 0) {
            throw new IllegalArgumentException("Koniec musí byť po začiatku.");
        }
        return new WorklogInterval(start, new WorklogDuration(seconds));
    }
}
