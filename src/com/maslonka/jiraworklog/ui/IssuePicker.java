package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePicker {
    private IssuePicker() {}

    static IssueMatch choose(Project project, String initialQuery) { return choose(project, initialQuery, text("use.issue")); }

    static IssueMatch choose(Project project, String initialQuery, String action) {
        var form = new IssuePickerForm(initialQuery);
        var search = new IssuePickerSearch(project, form);
        form.bind(search);
        IssuePickerPin.bind(form, search.site());
        var dialog = new FormDialog(project, text("choose.jira.issue"), action, form) {
            @Override public JComponent getPreferredFocusedComponent() { return form.query; }
            @Override protected ValidationInfo doValidate() {
                return form.results.selected() == null ? new ValidationInfo(text("select.an.issue"), form.results) : null;
            }
        };
        form.results.confirmOnDoubleClick(dialog);
        SwingUtilities.invokeLater(() -> {
            if (form.isShowing() && !search.started()) search.load(initialQuery);
        });
        try {
            return dialog.showAndGet() && search.currentSite() ? form.results.selected() : null;
        } finally {
            search.cancel();
        }
    }
}
