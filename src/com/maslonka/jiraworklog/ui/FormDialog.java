package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBLabel;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridLayout;

abstract class FormDialog extends DialogWrapper {
    private final JPanel fields;

    FormDialog(Project project, String title, String action, JPanel fields) {
        super(project);
        this.fields = fields;
        setTitle(title);
        setOKButtonText(action);
        setCancelButtonText(com.maslonka.jiraworklog.i18n.Texts.text("cancel"));
        init();
    }

    @Override
    protected JComponent createCenterPanel() {
        return fields;
    }
    static JPanel fields(Object... entries) {
        JPanel panel = new JPanel(new GridLayout(0, 2, com.intellij.util.ui.JBUI.scale(8), com.intellij.util.ui.JBUI.scale(6)));
        for (int i = 0; i < entries.length; i += 2) {
            var label = new JBLabel((String) entries[i]);
            var field = (JComponent) entries[i + 1];
            label.setLabelFor(field);
            panel.add(label);
            panel.add(field);
        }
        return panel;
    }

}
