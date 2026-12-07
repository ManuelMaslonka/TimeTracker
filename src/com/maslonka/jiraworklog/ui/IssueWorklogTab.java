package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import javax.swing.*;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWorklogTab {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private IssueWorklogTab() {}

    static JComponent create(List<IssueWorklog> worklogs, JButton log,
                                java.util.function.Consumer<IssueWorklog> editEntry,
                                java.util.function.Consumer<IssueWorklog> deleteEntry) {
        var panel = new JPanel(new BorderLayout());
        var commands = new JPanel(new CommandRow());
        commands.add(log);
        panel.add(commands, BorderLayout.NORTH);
        Object[][] rows = worklogs == null ? new Object[0][]
                : worklogs.stream().map(IssueWorklogTab::worklogRow).toArray(Object[][]::new);
        var entries = IssueActivityTable.tableOrMessage(worklogs != null, rows, "issue.activity.date", "issue.activity.author", "issue.activity.logged");
        panel.add(entries, BorderLayout.CENTER);
        if (entries instanceof JBScrollPane scroll && scroll.getViewport().getView() instanceof JBTable table) {
            IssueWorklogActions.addTo(commands, table, worklogs, editEntry, deleteEntry);
        }
        return panel;
    }

    private static Object[] worklogRow(IssueWorklog entry) {
        String author = entry.author().isBlank() ? text("issue.worklog.unknown") : entry.author();
        return new Object[]{entry.started().atZoneSameInstant(WorklogPeriod.ZONE).format(DATE_TIME),
                author, IssueTimeSummary.duration(entry.seconds())};
    }

}
