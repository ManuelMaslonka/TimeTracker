package com.maslonka.jiraworklog.ui;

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
        var dialog = new FormDialog(project, "Začiatok obdobia", "Použiť", calendar) {};
        return dialog.showAndGet() ? calendar.selected() : null;
    }

    static Draft logTime(Project project, String key, LocalDate day, WorklogEntry entry,
                         LocalTime start, String end, WorklogInterval proposal) {
        JTextField issue = new JTextField(key, 20);
        issue.setEditable(entry == null);
        JPanel issueInput = new JPanel(new BorderLayout(8, 0));
        issueInput.add(issue, BorderLayout.CENTER);
        if (entry == null) {
            JButton find = new JButton("Vybrať…");
            find.addActionListener(event -> {
                var chosen = IssuePicker.choose(project, issue.getText().strip());
                if (chosen != null) {
                    issue.setText(chosen.key());
                }
            });
            issueInput.add(find, BorderLayout.EAST);
        }

        var time = new WorklogTimeFields(day, entry, start, end, proposal);
        var dialog = new FormDialog(project, entry == null ? "Zapísať čas do Jiry" : "Upraviť worklog #" + entry.id(),
                entry == null ? "Odoslať do Jiry" : "Uložiť zmenu", time.form(issueInput)) {
            @Override
            public JComponent getPreferredFocusedComponent() { return entry == null ? issue : null; }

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
        String question = "Vymazať worklog #" + entry.id() + " na " + key + " z "
                + entry.day() + " (" + entry.duration().exact() + ")?";
        return Messages.showYesNoDialog(project, question, "Vymazať worklog z Jiry",
                "Vymazať", "Zrušiť", Messages.getWarningIcon()) == Messages.YES;
    }

    record Draft(String key, WorklogInterval interval) {}
}
