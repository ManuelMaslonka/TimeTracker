package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDescriptionEdit {
    private IssueDescriptionEdit() {}

    static boolean open(Project project, IssueDetailLocation target) {
        String title = text("issue.description.edit");
        try {
            var progress = ProgressManager.getInstance();
            var original = progress.runProcessWithProgressSynchronously(
                    () -> JiraConnection.require(target.site()).descriptions().read(target.issue().key()), title, false, project);
            var input = IssueDescriptionInput.from(original);
            var edited = IssueDescriptionEditor.show(project, title, input);
            if (edited == null || edited.equals(input.text()) || target.disconnected()) return false;
            var description = input.parse(edited);
            boolean saved = progress.runProcessWithProgressSynchronously(
                    () -> JiraConnection.require(target.site()).descriptions().update(target.issue().key(), original, description),
                    title, false, project);
            if (!saved) Messages.showWarningDialog(project, text("issue.description.conflict"), title);
            return saved;
        } catch (Exception ex) {
            Messages.showWarningDialog(project, text("issue.write.error"), title);
            return false;
        }
    }
}
