package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class DayWorklogRow {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private DayWorklogRow() {}

    static JPanel create(WorklogEntry entry, boolean canChange, Runnable edit, Runnable delete) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        row.setBorder(JBUI.Borders.empty(4, 8));
        String time = entry.started().atZoneSameInstant(WorklogPeriod.ZONE).format(TIME);
        JBLabel description = new JBLabel(time + " · " + entry.duration().exact());
        description.setIcon(AllIcons.General.History);
        boolean pending = PendingWorklog.MARKER.equals(entry.id());
        description.setToolTipText(pending ? text("saving.changes.to.jira") : "Worklog #" + entry.id());
        if (pending) row.setBorder(new WorklogPendingBorder(row.getBorder()));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 0));
        actions.add(button(text("edit"), AllIcons.Actions.Edit, canChange && !pending, edit));
        actions.add(button(text("delete"), AllIcons.General.Delete, canChange && !pending, delete));
        row.add(description, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    static JButton button(String label, javax.swing.Icon icon, boolean enabled, Runnable action) {
        JButton button = PluginButtons.button(label, icon);
        button.setEnabled(enabled);
        button.addActionListener(_ -> action.run());
        return button;
    }

}
