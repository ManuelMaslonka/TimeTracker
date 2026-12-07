package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static com.maslonka.jiraworklog.ui.TimelineColors.*;

final class TimelineTile {
    private TimelineTile() {}

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    static JButton create(LocalDate day, TimelineLayout.Slot slot, TimelineCanvas canvas) {
        var entry = slot.entry();
        var issue = slot.issue();
        var start = entry.started().atZoneSameInstant(WorklogPeriod.ZONE);
        String time = TIME.format(start) + " – " + TIME.format(start.plusSeconds(entry.duration().seconds()));
        JButton button = new JButton(issue.key() + " · " + entry.duration().exact());
        button.setHorizontalAlignment(SwingConstants.LEADING);
        button.setVerticalAlignment(SwingConstants.TOP);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(TILE);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, TILE_BORDER),
                JBUI.Borders.empty(4, 5)));
        button.setToolTipText(issue.key() + " · " + time + " · " + issue.summary());
        button.getAccessibleContext().setAccessibleName(issue.key() + ", " + time + ", " + issue.summary());
        if (day.equals(entry.day())) {
            boolean canResize = !start.plusSeconds(entry.duration().seconds()).toInstant()
                    .isAfter(day.plusDays(1).atStartOfDay(WorklogPeriod.ZONE).toInstant());
            var drag = new TimelineTileDrag(button, slot, canResize, canvas);
            button.addMouseListener(drag);
            button.addMouseMotionListener(drag);
            button.addActionListener(_ -> {
                if (!drag.moved()) {
                    canvas.openDay.accept(new DayEntriesPanel.Selection(issue.key(), entry.day()));
                }
            });
        } else {
            button.addActionListener(_ -> canvas.openDay.accept(new DayEntriesPanel.Selection(issue.key(), entry.day())));
        }
        return button;
    }
}
