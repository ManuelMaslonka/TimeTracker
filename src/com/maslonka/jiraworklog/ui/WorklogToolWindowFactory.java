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
        LanguageSettings.initialize();
        var bench = new Workbench();
        var progress = new ProgressPanel(project);
        Runnable syncProgress = () -> syncProgress(bench, progress);
        var worklog = new WorklogPanel(project, () -> {
            if (ProgressSettings.edit(project)) syncProgress.run();
        });
        bench.menu(worklog.settings());
        bench.add(worklog.footer, java.awt.BorderLayout.SOUTH);
        worklog.onStatus(bench::connection);
        bench.addView(text("timesheet"), worklog, () -> {});
        progress.onLogTime(key -> {
            bench.select(worklog);
            worklog.logForTask(key);
        });
        JiraIssuesContent.addTo(bench, project, worklog, progress);
        syncProgress.run();
        var manager = window.getContentManager();
        manager.addContent(manager.getFactory().createContent(bench, null, false));
    }

    private static void syncProgress(Workbench bench, ProgressPanel progress) {
        if (ProgressSettings.visible()) {
            bench.addView(text("progress.label"), progress, () -> progress.focusTable().requestFocusInWindow());
            progress.reload();
        } else bench.removeView(progress);
    }
}
