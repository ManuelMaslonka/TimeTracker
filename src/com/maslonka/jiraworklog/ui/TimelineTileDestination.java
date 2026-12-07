package com.maslonka.jiraworklog.ui;

import java.awt.Point;

final class TimelineTileDestination {
    private TimelineTileDestination() {}

    static TimelineLayout.Edit edit(TimelineCanvas canvas, TimelineLayout.Slot slot, Point point, Point anchor, boolean resize) {
        if (resize) return TimelineLayout.resize(slot, minutes(point.y, canvas.hourHeight));
        int width = Math.max(1, canvas.days.getWidth());
        int x = Math.clamp(point.x, 0, width - 1);
        int index = x * canvas.displayedPeriod.days() / width;
        int delta = minutes(point.y - anchor.y, canvas.hourHeight);
        return TimelineLayout.move(slot, canvas.displayedPeriod.start().plusDays(index), delta);
    }

    private static int minutes(int y, int hourHeight) { return Math.round((float) y * 60 / hourHeight); }
}
