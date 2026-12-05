package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProcessCanceledException;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueTransition;

import javax.swing.JComboBox;
import java.io.IOException;
import java.util.Objects;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraStatusDialog {
    private JiraStatusDialog() {}

    static void open(Project project, String site, DashboardIssue issue, Runnable refresh) {
        String title = text("dashboard.change.status") + " · " + issue.key();
        try {
            var transitions = ProgressManager.getInstance().runProcessWithProgressSynchronously(() ->
                    connect(site).issueTransitions(issue.key()), text("dashboard.transitions.loading"), true, project);
            var choices = transitions.stream().filter(transition -> !transition.needsInput()).toArray(IssueTransition[]::new);
            if (choices.length == 0) {
                Messages.showMessageDialog(project, text("dashboard.transitions.empty"), title, Messages.getInformationIcon());
                return;
            }

            var picker = new JComboBox<>(choices);
            var dialog = new FormDialog(project, title, text("dashboard.change.status"),
                    FormDialog.fields(text("status"), picker)) {};
            if (!dialog.showAndGet()) {
                return;
            }
            if (!Objects.equals(site, JiraConnection.configuredSite())) {
                Messages.showWarningDialog(project, text("dashboard.transitions.connection"), title);
                return;
            }

            var selected = (IssueTransition) picker.getSelectedItem();
            try {
                ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                    connect(site).transitionIssue(issue.key(), selected);
                    return null;
                }, text("dashboard.transitions.saving"), false, project);
            } catch (Exception ex) {
                Messages.showWarningDialog(project, text("dashboard.transitions.unconfirmed"), title);
            } finally {
                refresh.run();
            }
        } catch (ProcessCanceledException ignored) {
            // The user closed the progress dialog before choosing a transition.
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("dashboard.transitions.error"), title);
        }
    }

    private static JiraWorklogs connect(String site) throws IOException {
        var jira = JiraConnection.connect(site);
        if (jira == null) {
            throw new IOException();
        }
        return jira;
    }
}
