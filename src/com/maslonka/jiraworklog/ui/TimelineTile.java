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
        var openLogs = new DayEntriesPanel.Selection(issue.key(), entry.day());
        var colors = TimelineIssueTone.forType(issue.type());
        JButton button = new JButton() {
            @Override protected void paintBorder(java.awt.Graphics graphics) {
                super.paintBorder(graphics);
                if (openLogs.equals(canvas.selectedDay.get()) || isFocusOwner() || getModel().isRollover() || getModel().isPressed()) {
                    graphics.setColor(isFocusOwner() ? TimelineColors.RANGE_BORDER : colors.edge());
                    graphics.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                }
            }
        };
        button.setRolloverEnabled(true);
        button.setLayout(null);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(colors.fill());
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, JBUI.scale(3), 0, 0, colors.edge()),
                JBUI.Borders.empty(4, 5)));
        if (PendingWorklog.MARKER.equals(entry.id())) button.setBorder(new WorklogPendingBorder(button.getBorder()));
        button.setToolTipText((PendingWorklog.MARKER.equals(entry.id()) ? com.maslonka.jiraworklog.i18n.Texts.text("saving.changes.to.jira") + " · " : "") + issue.key() + " · " + time + " · " + entry.duration().exact() + " · " + issue.summary());
        button.getAccessibleContext().setAccessibleName(issue.key() + ", " + time + ", " + issue.summary());
        button.add(WorklogIssueLink.create(issue.key(), () -> canvas.openIssue.accept(issue)));
        button.add(new javax.swing.JLabel(entry.duration().exact()));
        var summary = new javax.swing.JLabel();
        summary.putClientProperty("html.disable", true);
        summary.setText(issue.summary());
        button.add(summary);
        var interval = new javax.swing.JLabel(time);
        interval.setForeground(com.intellij.ui.JBColor.namedColor("Label.infoForeground", button.getForeground()));
        button.add(interval);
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
