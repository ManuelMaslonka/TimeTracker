package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import java.io.IOException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWorklogSubmission {
    private IssueWorklogSubmission() {}

    static void run(Project project, Change change, Runnable success, IssueDetailLocation target, String title) {
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                change.apply(JiraConnection.require(target.site()));
                return null;
            }, text("saving.changes.to.jira"), false, project);
            success.run();
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying"), title);
        }
    }

    interface Change {
        void apply(JiraWorklogs jira) throws IOException, InterruptedException;
    }
}
