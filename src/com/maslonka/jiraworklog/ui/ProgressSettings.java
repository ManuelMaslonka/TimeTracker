package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;

import javax.swing.JComponent;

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
        var form = new ProgressSettingsForm(project);
        return new DialogWrapper(project) {
            {
                setTitle(text("progress.settings"));
                setOKButtonText(text("save"));
                setCancelButtonText(text("cancel"));
                init();
            }

            @Override protected JComponent createCenterPanel() { return form.form; }

            @Override
            protected ValidationInfo doValidate() {
                return form.validatePath();
            }

            @Override
            protected void doOKAction() {
                settings.setValue(TASKS_FOLDER, form.path.getText().strip());
                settings.setValue(SHOW_PROGRESS, form.show.isSelected());
                super.doOKAction();
            }
        }.showAndGet();
    }

}
