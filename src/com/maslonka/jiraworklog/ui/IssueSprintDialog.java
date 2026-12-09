package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.infrastructure.JiraSprintChoice;
import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;
import com.intellij.openapi.ui.ValidationInfo;
import javax.swing.JComponent;


import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueSprintDialog {
    private IssueSprintDialog() {}

    static void open(Project project, IssueDetailLocation target, JiraSprintAssignment current, Runnable refresh) {
        if (target.disconnected()) return;
        String title = text("issue.sprint.change");
        String key = target.issue().key();
        var progress = ProgressManager.getInstance();
        try {
            var sprints = progress.runProcessWithProgressSynchronously(
                    () -> JiraConnection.require(target.site()).sprints().choices(key), title, false, project);
            if (project.isDisposed() || target.disconnected()) return;
            var picker = new IssueSprintPicker(sprints, current);
            var dialog = new FormDialog(project, title, text("issue.sprint.change"), picker) {
                @Override public JComponent getPreferredFocusedComponent() { return picker.query; }
                @Override protected ValidationInfo doValidate() {
                    return picker.selected() == null ? new ValidationInfo(text("issue.sprint.select"), picker.list) : null;
                }
            };
            var selection = dialog.showAndGet() ? picker.selected() : null;
            if (selection == null || SprintChoiceRenderer.isCurrent(selection, current) || project.isDisposed() || target.disconnected()) return;
            progress.runProcessWithProgressSynchronously(() -> {
                JiraConnection.require(target.site()).sprints().move(key, selection instanceof JiraSprintChoice sprint ? sprint : null);
                return null;
            }, title, false, project);
            if (!project.isDisposed() && !target.disconnected()) refresh.run();
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("issue.sprint.error"), title);
        }
    }
}
