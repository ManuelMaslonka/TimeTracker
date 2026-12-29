package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
        boolean own = day.equals(entry.day()) && !PendingWorklog.MARKER.equals(entry.id());
        boolean canResize = own && !start.plusSeconds(entry.duration().seconds()).toInstant()
                .isAfter(day.plusDays(1).atStartOfDay(WorklogPeriod.ZONE).toInstant());
        JButton button = new JButton() {
            @Override protected void paintComponent(java.awt.Graphics graphics) {
                var g = (Graphics2D) graphics.create();
                try {
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int arc = JBUI.scale(8);
                    int width = getWidth() - 1;
                    int height = getHeight() - 1;
                    var shape = new java.awt.geom.RoundRectangle2D.Float(0, 0, width, height, arc, arc);
                    g.setColor(colors.fill());
                    g.fill(shape);
                    g.setColor(colors.edge());
                    g.clip(shape);
                    g.fillRect(0, 0, JBUI.scale(3), getHeight());
                    boolean selected = openLogs.equals(canvas.selectedDay.get()) || isFocusOwner();
                    if (selected) g.setColor(Look.KEY);
                    else if (!getModel().isRollover()) g.setComposite(java.awt.AlphaComposite.SrcOver.derive(.42f));
                    g.setStroke(new java.awt.BasicStroke(JBUI.scale(selected ? 4 : 2)));
                    g.draw(shape);
                    if (canResize && height >= JBUI.scale(18)) {
                        int mark = Math.min(JBUI.scale(20), width / 3);
                        g.setComposite(java.awt.AlphaComposite.SrcOver.derive(.8f));
                        g.setColor(colors.edge());
                        g.fillRoundRect((width - mark) / 2, height - JBUI.scale(4), mark, JBUI.scale(2), JBUI.scale(2), JBUI.scale(2));
                    }
                } finally {
                    g.dispose();
                }
            }
        };
        button.setRolloverEnabled(true);
        button.setLayout(null);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBackground(colors.fill());
        button.setBorder(JBUI.Borders.empty(4, 8, 4, 5));
        if (PendingWorklog.MARKER.equals(entry.id())) button.setBorder(new WorklogPendingBorder(button.getBorder()));
        button.setToolTipText((PendingWorklog.MARKER.equals(entry.id()) ? com.maslonka.jiraworklog.i18n.Texts.text("saving.changes.to.jira") + " · " : "") + issue.key() + " · " + time + " · " + entry.duration().exact() + " · " + issue.summary());
        button.getAccessibleContext().setAccessibleName(issue.key() + ", " + time + ", " + issue.summary());
        button.add(WorklogIssueLink.create(issue.key(), () -> canvas.openIssue.accept(issue)).tone(Look.TEXT));
        button.add(new javax.swing.JLabel(entry.duration().exact()));
        var summary = new WrappedLabel(issue.summary());
        button.add(summary);
        var interval = new javax.swing.JLabel(time);
        interval.setForeground(Look.MUTED);
        button.add(interval);
        for (var label : button.getComponents()) {
            float size = button.getFont().getSize2D() * (label == interval ? .77f : .85f);
            label.setFont(button.getFont().deriveFont(label instanceof JButton ? java.awt.Font.BOLD : java.awt.Font.PLAIN, size));
        }
        if (own) {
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
