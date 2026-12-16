package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import java.awt.event.HierarchyEvent;
import java.time.ZonedDateTime;
import javax.swing.JComponent;
import javax.swing.Timer;

final class TimelineClock {
    private TimelineClock() {}

    static void install(JComponent timeline, TimelineCanvas canvas) {
        Runnable update = () -> {
            canvas.now = ZonedDateTime.now(WorklogPeriod.ZONE);
            canvas.days.repaint();
        };
        var clock = new Timer(60_000, event -> {
            update.run();
            schedule((Timer) event.getSource());
        });
        clock.setRepeats(false);
        timeline.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (timeline.isShowing()) {
                update.run();
                schedule(clock);
            } else clock.stop();
        });
    }

    private static void schedule(Timer clock) {
        clock.setInitialDelay(60_000 - Math.floorMod(System.currentTimeMillis(), 60_000));
        clock.restart();
    }
}
