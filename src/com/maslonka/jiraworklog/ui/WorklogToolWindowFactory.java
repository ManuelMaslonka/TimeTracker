package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;

import static com.maslonka.jiraworklog.i18n.Texts.text;

public final class WorklogToolWindowFactory implements ToolWindowFactory, DumbAware {
    @Override
    public void createToolWindowContent(@org.jetbrains.annotations.NotNull Project project,
                                        @org.jetbrains.annotations.NotNull ToolWindow window) {
        var manager = window.getContentManager();
        LanguageSettings.initialize();
        var progress = new ProgressPanel(project);
        var progressTab = manager.getFactory().createContent(progress, text("progress.label"), false);
        progressTab.setPreferredFocusableComponent(progress.focusTable());
        Runnable syncProgress = () -> syncProgress(manager, progress, progressTab);
        var worklog = new WorklogPanel(project, () -> {
            if (ProgressSettings.edit(project)) syncProgress.run();
        });
        var worklogTab = manager.getFactory().createContent(worklog, text("timesheet"), false);
        manager.addContent(worklogTab);
        progress.onLogTime(key -> {
            manager.setSelectedContent(worklogTab);
            worklog.logForTask(key);
        });
        JiraIssuesContent.addTo(manager, project, worklog, worklogTab);
        syncProgress.run();
    }

    private static void syncProgress(com.intellij.ui.content.ContentManager manager, ProgressPanel progress,
                                     com.intellij.ui.content.Content progressTab) {
        if (ProgressSettings.visible()) {
            if (progressTab.getManager() == null) {
                manager.addContent(progressTab);
            }
            progress.reload();
        } else if (progressTab.getManager() != null) {
            manager.removeContent(progressTab, false);
        }
    }

}
