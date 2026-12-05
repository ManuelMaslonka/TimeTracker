package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;

public final class RisTasksWindow implements ToolWindowFactory, DumbAware {
    @Override
    public void createToolWindowContent(Project project, ToolWindow window) {
        var manager = window.getContentManager();
        LanguageSettings.initialize();
        var progress = new ProgressPanel(project);
        var progressTab = manager.getFactory().createContent(progress, text("progress.label"), false);
        progressTab.setPreferredFocusableComponent(progress.focusTable());
        Runnable syncProgress = () -> {
            if (ProgressSettings.visible()) {
                if (progressTab.getManager() == null) {
                    manager.addContent(progressTab);
                }
                progress.reload();
            } else if (progressTab.getManager() != null) {
                manager.removeContent(progressTab, false);
            }
        };

        var worklog = new WorklogPanel(project, () -> {
            if (ProgressSettings.edit(project)) {
                syncProgress.run();
            }
        });
        var worklogTab = manager.getFactory().createContent(worklog, text("timesheet"), false);
        manager.addContent(worklogTab);
        progress.onLogTime(key -> {
            manager.setSelectedContent(worklogTab);
            worklog.logForTask(key);
        });
        syncProgress.run();
    }
}
