package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueTransition;


import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraTransition {
    private JiraTransition() {}

    static void apply(Project project, String site, String key, IssueTransition selected, String title, Runnable refresh) {
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                JiraConnection.require(site).transitions().transitionIssue(key, selected);
                return null;
            }, text("dashboard.transitions.saving"), false, project);
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("dashboard.transitions.unconfirmed"), title);
        } finally {
            refresh.run();
        }
    }

}
