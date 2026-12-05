package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;

public record WorklogInterval(OffsetDateTime start, WorklogDuration duration) {
    public WorklogInterval {
        if (duration.seconds() <= 0) {
            throw new IllegalArgumentException(text("the.duration.must.be.positive"));
        }
    }

    public static OffsetDateTime resolve(LocalDateTime local, OffsetDateTime existing) {
        if (existing != null && existing.atZoneSameInstant(WorklogPeriod.ZONE).toLocalDateTime().equals(local)) {
            return existing;
        }
        var offsets = WorklogPeriod.ZONE.getRules().getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new IllegalArgumentException(text("this.time.does.not.exist.on.that.date.because.of.a.clock.change"));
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
            throw new IllegalArgumentException(text("end.time.must.be.after.start.time"));
        }
        return new WorklogInterval(start, new WorklogDuration(seconds));
    }
}
