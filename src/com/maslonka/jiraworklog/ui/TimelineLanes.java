package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.ui.TimelineLayout.Block;
import com.maslonka.jiraworklog.ui.TimelineLayout.Slot;

import java.util.ArrayList;
import java.util.List;

final class TimelineLanes {
    private TimelineLanes() {}

    static List<Block> assignLanes(List<Slot> slots) {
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
            if (lane == laneEnds.size()) laneEnds.add(slot.until());
            else laneEnds.set(lane, slot.until());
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

    private static void addGroup(List<Block> blocks, List<Slot> slots, int first, List<Integer> lanes, int count) {
        for (int i = 0; i < lanes.size(); i++) {
            blocks.add(new Block(slots.get(first + i), lanes.get(i), count));
        }
    }

}
