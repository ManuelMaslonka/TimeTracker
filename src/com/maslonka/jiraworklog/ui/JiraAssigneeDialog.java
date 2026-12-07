package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;

import javax.swing.JComponent;
import java.util.Objects;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeDialog {
    private JiraAssigneeDialog() {}

    static void open(Project project, String site, String key, Runnable refresh) {
        String title = text("issue.detail.assign") + " · " + key;
        var form = new JiraAssigneeForm();
        var dialog = new FormDialog(project, title, text("issue.detail.assign"), form) {
            @Override protected ValidationInfo doValidate() { return form.validateSelection(); }
            @Override public JComponent getPreferredFocusedComponent() { return form.query(); }
        };
        var lookup = new JiraAssigneeSearch(site, key, form, dialog::isDisposed);
        form.bind(lookup);
        lookup.load();
        try {
            if (!dialog.showAndGet()) return;
        } finally {
            lookup.cancel();
        }
        if (!Objects.equals(site, JiraConnection.configuredSite())) {
            Messages.showWarningDialog(project, text("dashboard.transitions.connection"), title);
            return;
        }
        JiraAssigneeUpdate.assign(project, site, key, title, form.selected(), refresh);
    }
}
