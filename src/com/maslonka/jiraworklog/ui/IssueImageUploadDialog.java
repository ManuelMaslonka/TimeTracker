package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueImageUploadDialog {
    private IssueImageUploadDialog() {}

    static boolean open(Project project, IssueDetailLocation target) {
        String title = text("issue.image.add");
        var chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(title, "png", "jpg", "jpeg", "gif", "webp", "bmp", "tiff"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION || target.disconnected()) return false;
        var file = chooser.getSelectedFile().toPath();
        try {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                JiraConnection.require(target.site()).descriptions().addImage(target.issue().key(), file);
                return null;
            }, title, false, project);
            return true;
        } catch (Exception _) {
            Messages.showWarningDialog(project, text("issue.write.error"), title);
            return false;
        }
    }
}
