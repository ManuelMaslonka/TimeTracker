package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;

import javax.swing.*;
import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import static com.maslonka.jiraworklog.ui.DayWorklogRow.button;

record DayEntriesContent(DayEntriesPanel.Selection day, boolean canChange, Runnable clear,
                         Consumer<WorklogEntry> logTime, Consumer<WorklogEntry> deleteEntry) {
    JPanel header(Runnable openIssue) {
        var title = new JPanel(new BorderLayout(0, JBUI.scale(3)));
        var link = WorklogIssueLink.create(day.key(), openIssue);
        link.setHorizontalAlignment(SwingConstants.LEADING);
        title.add(link, BorderLayout.NORTH);
        var date = new JBLabel(day.day().format(java.time.format.DateTimeFormatter.ofLocalizedDate(
                java.time.format.FormatStyle.MEDIUM).withLocale(com.maslonka.jiraworklog.i18n.Texts.locale())));
        date.setForeground(com.intellij.ui.JBColor.namedColor("Label.infoForeground", com.intellij.ui.JBColor.GRAY));
        title.add(date, BorderLayout.SOUTH);
        JButton close = button(null, AllIcons.Actions.Close, true, clear);
        close.setToolTipText(text("close.day.entries"));
        close.getAccessibleContext().setAccessibleName(text("close.day.entries"));
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBorder(JBUI.Borders.empty(6, 8));
        header.add(title, BorderLayout.CENTER);
        var actions = new JPanel(new java.awt.GridBagLayout());
        actions.setOpaque(false);
        actions.add(close);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    JBScrollPane entries(List<WorklogEntry> entries) {
        JPanel items = new JPanel();
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        if (entries.isEmpty()) {
            JBLabel empty = new JBLabel(text("no.entries"));
            empty.setBorder(JBUI.Borders.empty(8));
            items.add(empty);
        }
        for (WorklogEntry entry : entries) {
            items.add(DayWorklogRow.create(entry, canChange, () -> logTime.accept(entry), () -> deleteEntry.accept(entry)));
        }
        return new JBScrollPane(items);
    }

    JPanel footer() {
        var footer = new JPanel(new CommandRow());
        footer.add(button(text("new.entry"), AllIcons.General.Add, canChange, () -> logTime.accept(null)));
        return footer;
    }
}
