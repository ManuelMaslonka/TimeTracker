package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.ui.TimelineLayout.Slot;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.maslonka.jiraworklog.ui.TimelineLayout.MINUTES_PER_DAY;
import static com.maslonka.jiraworklog.ui.TimelineLayout.MIN_TILE_MINUTES;

final class TimelineSlots {
    private TimelineSlots() {}

    static List<Slot> forDay(WorklogReport report, LocalDate day) {
        Instant first = day.atStartOfDay(WorklogPeriod.ZONE).toInstant();
        Instant last = day.plusDays(1).atStartOfDay(WorklogPeriod.ZONE).toInstant();
        List<Slot> slots = new ArrayList<>();
        for (var issue : report.issues()) {
            for (var entry : issue.entries()) {
                Instant start = entry.started().toInstant();
                Instant end = start.plusSeconds(entry.duration().seconds());
                if (entry.duration().seconds() == 0 || !start.isBefore(last) || !end.isAfter(first)) {
                    continue;
                }
                int from = start.isBefore(first) ? 0 : start.atZone(WorklogPeriod.ZONE).toLocalTime().toSecondOfDay() / 60;
                int until = end.isBefore(last)
                        ? (end.atZone(WorklogPeriod.ZONE).toLocalTime().toSecondOfDay() + 59) / 60
                        : MINUTES_PER_DAY;
                // Keep short blocks clickable without painting over the following worklog.
                int minimumUntil = Math.min(from + MIN_TILE_MINUTES, MINUTES_PER_DAY);
                slots.add(new Slot(issue, entry, from, Math.clamp(until, minimumUntil, MINUTES_PER_DAY)));
            }
        }
        slots.sort(Comparator.comparingInt(Slot::from).thenComparing(slot -> slot.entry().started().toInstant()));
        return slots;
    }

}
