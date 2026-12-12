package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.JButton;
import javax.swing.JPanel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDescriptionActions extends JPanel {
    private final JButton edit = PluginButtons.button(text("issue.description.edit"), com.intellij.icons.AllIcons.Actions.Edit);
    private final JButton image = PluginButtons.button(text("issue.image.add"), com.intellij.icons.AllIcons.Actions.Upload);

    IssueDescriptionActions() {
        super(new CommandRow());
        add(edit);
        add(image);
        ready(false);
    }

    JPanel panel(javax.swing.JTextPane document) {
        var panel = new JPanel(new java.awt.BorderLayout());
        panel.add(this, java.awt.BorderLayout.NORTH);
        panel.add(IssueTextScroll.create(document), java.awt.BorderLayout.CENTER);
        return panel;
    }

    void ready(boolean ready) {
        edit.setEnabled(ready);
        image.setEnabled(ready);
    }

    void bind(Project project, IssueDetailLocation target, Runnable reload) {
        IssueButtonAction.replace(edit, () -> {
            if (!target.disconnected() && IssueDescriptionEdit.open(project, target)) reload.run();
        });
        IssueButtonAction.replace(image, () -> {
            if (!target.disconnected() && IssueImageUploadDialog.open(project, target)) reload.run();
        });
    }
}
