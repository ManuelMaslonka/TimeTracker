package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.LocalDate;
import java.util.List;

final class TimelineLayout {
    static final int MINUTES_PER_DAY = 24 * 60;
    static final int MIN_TILE_MINUTES = 15;

    private TimelineLayout() {}

    static List<Block> blocks(WorklogReport report, LocalDate day) {
        return TimelineLanes.assignLanes(TimelineSlots.forDay(report, day));
    }

    static Range snapRange(LocalDate day, int anchor, int current) {
        int from = Math.clamp(nearestQuarter(Math.min(anchor, current)), 0, MINUTES_PER_DAY - 15);
        int until = Math.clamp(nearestQuarter(Math.max(anchor, current)), from + 15, MINUTES_PER_DAY);
        return new Range(day, from, until);
    }

    private static int nearestQuarter(int minute) {
        return Math.clamp(Math.round(minute / 15f) * 15L, 0, MINUTES_PER_DAY);
    }

    static Edit move(Slot slot, LocalDate destination, int deltaMinutes) {
        int start = Math.clamp(nearestQuarter(slot.from() + deltaMinutes), 0, MINUTES_PER_DAY - 15);
        long visibleMinutes = (slot.entry().duration().seconds() + 59) / 60;
        int end = Math.clamp(start + Math.max(MIN_TILE_MINUTES, visibleMinutes), start + MIN_TILE_MINUTES,
                MINUTES_PER_DAY);
        return new Edit(slot, new Range(destination, start, end), false);
    }

    static Edit resize(Slot slot, int endMinute) {
        int minEnd = (slot.from() / 15 + 1) * 15;
        int end = Math.clamp(nearestQuarter(endMinute), minEnd, MINUTES_PER_DAY);
        return new Edit(slot, new Range(slot.entry().day(), slot.from(), end), true);
    }

    record Edit(Slot slot, Range range, boolean resize) {
        WorklogInterval interval() {
            if (resize) {
                return WorklogInterval.until(slot.entry().started(), range.day().atStartOfDay().plusMinutes(range.until()));
            }
            var local = range.day().atStartOfDay().plusMinutes(range.from());
            return new WorklogInterval(WorklogInterval.resolve(local, slot.entry().started()), slot.entry().duration());
        }
    }

    record Range(LocalDate day, int from, int until) {}

    record Slot(WorklogReport.Issue issue, WorklogEntry entry, int from, int until) {}
    record Block(Slot slot, int lane, int lanes) {}
}
