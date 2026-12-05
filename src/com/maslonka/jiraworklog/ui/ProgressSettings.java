package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.nio.file.Files;
import java.nio.file.Path;

final class ProgressSettings {
    private static final String TASKS_FOLDER = "jira.worklog.tracker.tasks.folder";
    private static final String SHOW_PROGRESS = "jira.worklog.tracker.show.progress";

    private ProgressSettings() {}

    static boolean visible() {
        return PropertiesComponent.getInstance().getBoolean(SHOW_PROGRESS, false);
    }

    static String folder() {
        return PropertiesComponent.getInstance().getValue(TASKS_FOLDER, System.getenv().getOrDefault("RIS_TASKS_DIR", ""));
    }

    static boolean edit(Project project) {
        var settings = PropertiesComponent.getInstance();
        JCheckBox show = new JCheckBox(text("show.progress.tab"), settings.getBoolean(SHOW_PROGRESS, false));
        JTextField path = new JTextField(folder(), 33);
        JButton browse = new JButton(text("choose.folder"));
        browse.addActionListener(event -> FileChooser.chooseFile(
                FileChooserDescriptorFactory.createSingleFolderDescriptor().withTitle(text("tasks.folder")),
                project, null, file -> path.setText(file.getPath())));
        JPanel pathPanel = new JPanel(new BorderLayout(8, 0));
        pathPanel.add(path, BorderLayout.CENTER);
        pathPanel.add(browse, BorderLayout.EAST);
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.add(show, BorderLayout.NORTH);
        form.add(pathPanel, BorderLayout.CENTER);

        return new DialogWrapper(project) {
            {
                setTitle(text("progress.settings"));
                setOKButtonText(text("save"));
                setCancelButtonText(text("cancel"));
                init();
            }

            @Override protected JComponent createCenterPanel() { return form; }

            @Override
            protected ValidationInfo doValidate() {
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

            @Override
            protected void doOKAction() {
                settings.setValue(TASKS_FOLDER, path.getText().strip());
                settings.setValue(SHOW_PROGRESS, show.isSelected());
                super.doOKAction();
            }
        }.showAndGet();
    }

}
