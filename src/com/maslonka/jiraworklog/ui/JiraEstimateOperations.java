package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProcessCanceledException;
import com.intellij.openapi.progress.ProgressManager;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import java.io.IOException;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraEstimateOperations {
    private JiraEstimateOperations() {}

    static boolean allowed(Project project, String site, String key, String title) {
        try {
            boolean allowed = ProgressManager.getInstance().runProcessWithProgressSynchronously(
                    () -> require(site).estimates().canEditEstimates(key), title, true, project);
            if (!allowed) {
                Messages.showWarningDialog(project, text("issue.estimate.not.editable"), title);
                return false;
            }
        } catch (ProcessCanceledException _) {
            return false;
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("issue.estimate.not.editable"), title);
            return false;
        }

        return true;
    }

    static boolean submit(Project project, String site, String key, String title, String newOriginal, String newRemaining) {
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                require(site).estimates().updateEstimates(key, newOriginal, newRemaining);
                return null;
            }, title, false, project);
            return true;
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("issue.estimate.unconfirmed"), title);
            return false;
        }
    }

    private static JiraWorklogs require(String site) throws IOException {
        var jira = JiraConnection.connect(site);
        if (jira == null) throw new IOException();
        return jira;
    }
}
