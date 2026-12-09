package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;

import javax.swing.*;
import java.awt.BorderLayout;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressSettingsForm {
    final JCheckBox show;
    final JTextField path;
    final JPanel form;

    ProgressSettingsForm(Project project) {
        show = new JCheckBox(text("show.progress.tab"), ProgressSettings.visible());
        path = new JTextField(ProgressSettings.folder(), 33);
        JButton browse = PluginButtons.button(text("choose.folder"));
        browse.addActionListener(_ -> FileChooser.chooseFile(
                FileChooserDescriptorFactory.createSingleFolderDescriptor().withTitle(text("tasks.folder")),
                project, null, file -> path.setText(file.getPath())));
        JPanel pathPanel = new JPanel(new BorderLayout(8, 0));
        pathPanel.add(path, BorderLayout.CENTER);
        pathPanel.add(browse, BorderLayout.EAST);
        form = new JPanel(new BorderLayout(0, 8));
        form.add(show, BorderLayout.NORTH);
        form.add(pathPanel, BorderLayout.CENTER);
    }

    ValidationInfo validatePath() {
        String value = path.getText().strip();
        if (value.isEmpty() && !show.isSelected()) {
            return null;
        }
        try {
            if (value.isEmpty() || !Path.of(value).isAbsolute() || !Files.isDirectory(Path.of(value))) {
                return new ValidationInfo(text("choose.an.existing.tasks.folder"), path);
            }
        } catch (java.nio.file.InvalidPathException _) {
            return new ValidationInfo(text("enter.a.valid.folder.path"), path);
        }
        return null;
    }
}
