package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

import static com.maslonka.jiraworklog.i18n.Texts.text;

/** One worklog as a card: its time, length and what can be done with it. */
final class DayWorklogRow {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private DayWorklogRow() {}

    /** @param heading what is above the time, null for nothing */
    static JPanel create(JComponent heading, WorklogEntry entry, boolean canChange, Runnable edit, Runnable delete) {
        var start = entry.started().atZoneSameInstant(WorklogPeriod.ZONE);
        var time = new JLabel(TIME.format(start) + " – " + TIME.format(start.plusSeconds(entry.duration().seconds())),
                Look.icon("clock"), SwingConstants.LEADING);
        time.setIconTextGap(JBUI.scale(8));
        var duration = new JLabel(entry.duration().exact());
        for (var label : new JLabel[]{time, duration}) {
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            label.setForeground(Look.TEXT);
        }
        boolean pending = PendingWorklog.MARKER.equals(entry.id());
        time.setToolTipText(pending ? text("saving.changes.to.jira") : "Worklog #" + entry.id());
        var line = new JPanel(new BorderLayout(JBUI.scale(8), 0));
        line.setOpaque(false);
        line.add(time, BorderLayout.CENTER);
        line.add(duration, BorderLayout.EAST);
        var actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        actions.setOpaque(false);
        actions.add(action(PluginButtons.button(text("edit"), AllIcons.Actions.Edit), canChange && !pending, edit));
        actions.add(Box.createHorizontalStrut(JBUI.scale(6)));
        var remove = PluginButtons.danger(null, Look.icon("trash"));
        remove.setToolTipText(text("delete"));
        remove.getAccessibleContext().setAccessibleName(text("delete"));
        actions.add(action(remove, canChange && !pending, delete));
        var card = new Look.Box(new BorderLayout(0, JBUI.scale(9)), TimelineColors.SURFACE);
        card.setBorder(JBUI.Borders.empty(10));
        if (pending) card.setBorder(new WorklogPendingBorder(card.getBorder()));
        if (heading != null) card.add(heading, BorderLayout.NORTH);
        card.add(line, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    static JButton action(JButton button, boolean enabled, Runnable action) {
        button.setEnabled(enabled);
        button.addActionListener(_ -> action.run());
        return button;
    }
}
