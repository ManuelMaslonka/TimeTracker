package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDescriptionEditor {
    private IssueDescriptionEditor() {}

    static String show(Project project, String title, IssueDescriptionInput input) {
        var editor = new JTextArea(input.text(), 16, 64);
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        var panel = new JPanel(new BorderLayout());
        panel.add(new JBScrollPane(editor), BorderLayout.CENTER);
        panel.add(IssueDescriptionToolbar.create(editor), BorderLayout.NORTH);
        var dialog = new FormDialog(project, title, text("save.changes"), panel) {
            @Override protected ValidationInfo doValidate() {
                if (input.text().equals(editor.getText())) return null;
                try {
                    input.parse(editor.getText());
                    return null;
                } catch (RuntimeException _) {
                    return new ValidationInfo(text("issue.description.invalid"), editor);
                }
            }
        };
        return dialog.showAndGet() ? editor.getText() : null;
    }
}
