package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class TimelineLayout {
    static final int MINUTES_PER_DAY = 24 * 60;
    private static final int MIN_TILE_MINUTES = 15;

    private TimelineLayout() {}

    static List<Block> blocks(WorklogReport report, LocalDate day) {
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
        return assignLanes(slots);
    }

    private static List<Block> assignLanes(List<Slot> slots) {
        List<Block> blocks = new ArrayList<>();
        List<Integer> laneEnds = new ArrayList<>();
        List<Integer> lanes = new ArrayList<>();
        int firstInGroup = 0;
        int groupEnd = 0;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (i > firstInGroup && slot.from() >= groupEnd) {
                addGroup(blocks, slots, firstInGroup, lanes, laneEnds.size());
                lanes.clear();
                laneEnds.clear();
                firstInGroup = i;
            }
            int lane = availableLane(laneEnds, slot.from());
            setLaneEnd(laneEnds, lane, slot.until());
            lanes.add(lane);
            groupEnd = Math.max(groupEnd, slot.until());
        }
        addGroup(blocks, slots, firstInGroup, lanes, laneEnds.size());
        return blocks;
    }

    private static int availableLane(List<Integer> laneEnds, int from) {
        int lane = 0;
        while (lane < laneEnds.size() && laneEnds.get(lane) > from) {
            lane++;
        }
        return lane;
    }

    private static void setLaneEnd(List<Integer> laneEnds, int lane, int until) {
        if (lane == laneEnds.size()) {
            laneEnds.add(until);
        } else {
            laneEnds.set(lane, until);
        }
    }

    private static void addGroup(List<Block> blocks, List<Slot> slots, int first, List<Integer> lanes, int count) {
        for (int i = 0; i < lanes.size(); i++) {
            blocks.add(new Block(slots.get(first + i), lanes.get(i), count));
        }
    }

    static Range snapRange(LocalDate day, int anchor, int current) {
        int from = Math.clamp(nearestQuarter(Math.min(anchor, current)), 0, MINUTES_PER_DAY - 15);
        int until = Math.clamp(nearestQuarter(Math.max(anchor, current)), from + 15, MINUTES_PER_DAY);
        return new Range(day, from, until);
    }

    private static int nearestQuarter(int minute) {
        long rounded = Math.round(minute / 15f) * 15L;
        return Math.toIntExact(Math.clamp(rounded, 0L, MINUTES_PER_DAY));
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
