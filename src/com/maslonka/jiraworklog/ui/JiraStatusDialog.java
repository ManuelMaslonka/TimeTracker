package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProcessCanceledException;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueTransition;

import javax.swing.JComboBox;
import java.util.Objects;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraStatusDialog {
    private JiraStatusDialog() {}

    static void open(Project project, String site, DashboardIssue issue, Runnable refresh) {
        String title = text("dashboard.change.status") + " · " + issue.key();
        try {
            var transitions = ProgressManager.getInstance().runProcessWithProgressSynchronously(() ->
                    JiraTransition.connect(site).transitions().issueTransitions(issue.key()), text("dashboard.transitions.loading"), true, project);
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
            JiraTransition.apply(project, site, issue.key(), selected, title, refresh);
        } catch (ProcessCanceledException ignored) {
            // The user closed the progress dialog before choosing a transition.
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("dashboard.transitions.error"), title);
        }
    }

}
