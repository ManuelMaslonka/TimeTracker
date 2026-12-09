package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogReport;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.Locale;

import com.maslonka.jiraworklog.ui.WorklogDialogs.Draft;

final class WorklogEntryDialog {
    private WorklogEntryDialog() {}

    static Draft show(Project project, String key, WorklogEntry entry, WorklogTimeFields time, boolean chooseIssue) {
        JTextField issue = new JTextField(key, 20);
        issue.setEditable(chooseIssue);
        JPanel issueInput = new JPanel(new BorderLayout(8, 0));
        issueInput.add(issue, BorderLayout.CENTER);
        if (chooseIssue) {
            JButton find = PluginButtons.button(text("choose"));
            find.addActionListener(_ -> {
                var chosen = IssuePicker.choose(project, issue.getText().strip());
                if (chosen != null) {
                    issue.setText(chosen.key());
                }
            });
            issueInput.add(find, BorderLayout.EAST);
        }

        var dialog = new FormDialog(project, entry == null ? text("log.time.in.jira") : text("edit.worklog") + entry.id(),
                text(entry == null ? "submit.to.jira" : "save.changes"), time.form(issueInput)) {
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

}
