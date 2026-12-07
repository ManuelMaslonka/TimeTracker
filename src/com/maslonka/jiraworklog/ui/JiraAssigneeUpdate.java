package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.AssignableUser;

import java.io.IOException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeUpdate {
    private JiraAssigneeUpdate() {}

    static void assign(Project project, String site, String key, String title, AssignableUser selected, Runnable refresh) {
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                connect(site).assignees().assignIssue(key, selected);
                return null;
            }, title, false, project);
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("issue.detail.assign.error"), title);
        } finally {
            refresh.run();
        }
    }

    static JiraWorklogs connect(String site) throws IOException {
        var jira = JiraConnection.connect(site);
        if (jira == null) throw new IOException();
        return jira;
    }
}
