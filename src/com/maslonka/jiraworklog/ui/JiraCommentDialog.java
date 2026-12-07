package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.Objects;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraCommentDialog {
    private JiraCommentDialog() {}

    static boolean open(Project project, String site, String key) {
        var editor = new JTextArea(8, 44);
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.getAccessibleContext().setAccessibleName(text("issue.comment.add"));
        var content = new JPanel(new BorderLayout());
        content.add(new JBScrollPane(editor), BorderLayout.CENTER);
        String title = text("issue.comment.add") + " · " + key;
        return new FormDialog(project, title, text("submit.to.jira"), content) {
            @Override public JComponent getPreferredFocusedComponent() { return editor; }

            @Override protected ValidationInfo doValidate() {
                return editor.getText().isBlank() ? new ValidationInfo(text("issue.comment.empty"), editor) : null;
            }

            @Override protected void doOKAction() {
                if (editor.getText().isBlank()) {
                    super.doOKAction();
                    return;
                }
                if (!Objects.equals(site, JiraConnection.configuredSite())) {
                    Messages.showWarningDialog(project, text("dashboard.transitions.connection"), title);
                    return;
                }
                String body = editor.getText().strip();
                try {
                    ProgressManager.getInstance().runProcessWithProgressSynchronously(() -> {
                        var jira = JiraConnection.connect(site);
                        if (jira == null) throw new IOException();
                        jira.comments().addComment(key, body);
                        return null;
                    }, title, false, project);
                    super.doOKAction();
                } catch (Exception ex) {
                    Messages.showWarningDialog(project, text("issue.comment.unconfirmed"), title);
                }
            }
        }.showAndGet();
    }
}
