package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.ProcessCanceledException;
import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;

import javax.swing.*;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

record IssueImageGallery(IssueDetailLocation location, List<JiraImageAttachment> images, List<JLabel> labels) {
    boolean contains(int index) { return index >= 0 && index < images.size(); }

    boolean show(JDialog dialog, int index) {
        if (!contains(index) || location.disconnected()) return false;
        var image = images.get(index);
        Icon icon = labels.get(index).getIcon();
        try {
            var larger = ProgressManager.getInstance().runProcessWithProgressSynchronously(() ->
                    IssueImageSource.large(JiraConnection.require(location.site()).issues(), image),
                    text("issue.images"), true, null);
            if (larger != null) icon = larger;
        } catch (ProcessCanceledException _) {
            return false;
        } catch (Exception _) {
            // Fall back to the image already shown in the description.
        }
        if (location.disconnected()) return false;
        dialog.setTitle(image.filename() + " (" + (index + 1) + "/" + images.size() + ")");
        dialog.setContentPane(icon == null ? unavailable() : new IssueFittedImage(icon, image.filename()));
        dialog.validate();
        dialog.repaint();
        return true;
    }

    private static JPanel unavailable() {
        var panel = new JPanel(new java.awt.BorderLayout());
        panel.add(new JLabel(text("issue.image.unavailable"), SwingConstants.CENTER));
        return panel;
    }
}
