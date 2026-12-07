package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;

import java.util.Objects;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraEstimateDialog {
    private JiraEstimateDialog() {}

    static boolean open(Project project, String site, IssueDetails issue) {
        String title = text("issue.estimate.edit") + " · " + issue.key();
        return JiraEstimateOperations.allowed(project, site, issue.key(), title) && show(project, site, issue, title);
    }

    private static boolean show(Project project, String site, IssueDetails issue, String title) {
        var form = new JiraEstimateForm(issue);
        final boolean[] saved = {false};
        var dialog = new FormDialog(project, title, text("save.changes"), form) {
            @Override protected ValidationInfo doValidate() {
                return form.validateFields();
            }

            @Override protected void doOKAction() {
                if (doValidate() != null) {
                    super.doOKAction();
                    return;
                }
                if (!Objects.equals(site, JiraConnection.configuredSite())) {
                    Messages.showWarningDialog(project, text("dashboard.transitions.connection"), title);
                    return;
                }
                String newOriginal = form.newOriginal();
                String newRemaining = form.newRemaining();
                if (newOriginal == null && newRemaining == null) {
                    super.doOKAction();
                    return;
                }
                if (JiraEstimateOperations.submit(project, site, issue.key(), title, newOriginal, newRemaining)) {
                    saved[0] = true;
                    super.doOKAction();
                }
            }
        };
        return dialog.showAndGet() && saved[0];
    }

}
