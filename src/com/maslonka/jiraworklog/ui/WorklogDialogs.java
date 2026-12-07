package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

final class WorklogDialogs {
    private WorklogDialogs() {}

    static LocalDate chooseStart(Project project, LocalDate current, WorklogPeriod.Mode mode) {
        var calendar = new PeriodCalendar(current, mode, LocalDate::now);
        var dialog = new FormDialog(project, text("period.start"), text("apply"), calendar) {};
        return dialog.showAndGet() ? calendar.selected() : null;
    }

    static Draft logTime(Project project, String key, LocalDate day, WorklogEntry entry,
                         LocalTime start, String end, WorklogInterval proposal) {
        return logTime(project, key, day, entry, start, end, proposal, entry == null);
    }

    static Draft logTimeForIssue(Project project, String key, LocalDate day, LocalTime start) {
        return logTime(project, key, day, null, start, null, null, false);
    }

    private static Draft logTime(Project project, String key, LocalDate day, WorklogEntry entry,
                                 LocalTime start, String end, WorklogInterval proposal, boolean chooseIssue) {
        JTextField issue = new JTextField(key, 20);
        issue.setEditable(chooseIssue);
        JPanel issueInput = new JPanel(new BorderLayout(8, 0));
        issueInput.add(issue, BorderLayout.CENTER);
        if (chooseIssue) {
            JButton find = new JButton(text("choose"));
            find.addActionListener(event -> {
                var chosen = IssuePicker.choose(project, issue.getText().strip());
                if (chosen != null) {
                    issue.setText(chosen.key());
                }
            });
            issueInput.add(find, BorderLayout.EAST);
        }

        var time = new WorklogTimeFields(day, entry, start, end, proposal);
        var dialog = new FormDialog(project, entry == null ? text("log.time.in.jira") : text("edit.worklog") + entry.id(),
                entry == null ? text("submit.to.jira") : text("save.changes"), time.form(issueInput)) {
            @Override
            public JComponent getPreferredFocusedComponent() { return chooseIssue ? issue : null; }

            @Override
            protected ValidationInfo doValidate() {
                try {
                    WorklogReport.validateIssueKey(issue.getText().strip().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ex) {
                    return new ValidationInfo(ex.getMessage(), issue);
                }
                return time.validateFields();
            }
        };
        return dialog.showAndGet()
                ? new Draft(issue.getText().strip().toUpperCase(Locale.ROOT), time.interval()) : null;
    }

    static boolean confirmDelete(Project project, String key, WorklogEntry entry) {
        String question = text("delete.worklog") + entry.id() + text("on") + key + text("from")
                + entry.day() + " (" + entry.duration().exact() + ")?";
        return Messages.showYesNoDialog(project, question, text("delete.jira.worklog"),
                text("delete"), text("cancel"), Messages.getWarningIcon()) == Messages.YES;
    }

    record Draft(String key, WorklogInterval interval) {}
}
