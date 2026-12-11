package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

final class TimelineTile {
    private TimelineTile() {}

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    static JButton create(LocalDate day, TimelineLayout.Slot slot, TimelineCanvas canvas) {
        var entry = slot.entry();
        var issue = slot.issue();
        var start = entry.started().atZoneSameInstant(WorklogPeriod.ZONE);
        String time = TIME.format(start) + " – " + TIME.format(start.plusSeconds(entry.duration().seconds()));
        JButton button = new JButton();
        var colors = TimelineIssueTone.forType(issue.type());
        button.setLayout(null);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(colors.fill());
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, colors.edge()),
                JBUI.Borders.empty(4, 5)));
        if (PendingWorklog.MARKER.equals(entry.id())) button.setBorder(new WorklogPendingBorder(button.getBorder()));
        button.setToolTipText((PendingWorklog.MARKER.equals(entry.id()) ? com.maslonka.jiraworklog.i18n.Texts.text("saving.changes.to.jira") + " · " : "") + issue.key() + " · " + time + " · " + entry.duration().exact() + " · " + issue.summary());
        button.getAccessibleContext().setAccessibleName(issue.key() + ", " + time + ", " + issue.summary());
        var openLogs = new DayEntriesPanel.Selection(issue.key(), entry.day());
        button.add(WorklogIssueLink.create(issue.key(), () -> canvas.openIssue.accept(issue)));
        button.add(new javax.swing.JLabel(entry.duration().exact()));
        if (day.equals(entry.day()) && !PendingWorklog.MARKER.equals(entry.id())) {
            boolean canResize = !start.plusSeconds(entry.duration().seconds()).toInstant()
                    .isAfter(day.plusDays(1).atStartOfDay(WorklogPeriod.ZONE).toInstant());
            var drag = new TimelineTileDrag(button, slot, canResize, canvas);
            button.addMouseListener(drag);
            button.addMouseMotionListener(drag);
            button.addActionListener(_ -> {
                if (!drag.moved()) canvas.openDay.accept(openLogs);
            });
        } else {
            button.addActionListener(_ -> canvas.openDay.accept(openLogs));
        }
        return button;
    }
}
