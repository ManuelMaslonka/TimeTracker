package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import javax.swing.*;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDailyWorklogTab {
    private IssueDailyWorklogTab() {}

    static JComponent create(List<IssueWorklog> worklogs) {
        var days = new TreeMap<LocalDate, Long>(Comparator.reverseOrder());
        if (worklogs != null) {
            for (var entry : worklogs) {
                var day = entry.started().atZoneSameInstant(WorklogPeriod.ZONE).toLocalDate();
                days.merge(day, entry.seconds(), Long::sum);
            }
        }
        var rows = days.entrySet().stream().map(entry -> new Object[]{
                entry.getKey().toString(), IssueTimeSummary.duration(entry.getValue())
        }).toArray(Object[][]::new);
        var panel = new JPanel(new BorderLayout());
        var hint = new JBLabel(text("issue.activity.visible"));
        hint.setBorder(JBUI.Borders.empty(4, 8));
        panel.add(hint, BorderLayout.NORTH);
        panel.add(IssueActivityTable.tableOrMessage(worklogs != null, rows, "issue.activity.date", "issue.activity.logged"));
        return panel;
    }

}
