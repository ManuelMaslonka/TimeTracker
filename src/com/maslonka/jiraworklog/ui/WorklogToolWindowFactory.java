package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.content.ContentManagerEvent;
import com.intellij.ui.content.ContentManagerListener;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.ScrollPaneConstants;
import java.util.ArrayList;
import java.util.function.Consumer;

public final class WorklogToolWindowFactory implements ToolWindowFactory, DumbAware {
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
        Consumer<String> logIssue = key -> {
            manager.setSelectedContent(worklogTab);
            worklog.logForTask(key);
        };
        progress.onLogTime(logIssue);
        var dashboard = new JPanel();
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));
        var sections = new ArrayList<JiraIssuesPanel>();
        Runnable refreshIssues = () -> sections.forEach(JiraIssuesPanel::refresh);
        for (var filter : JiraIssuesPanel.Filter.values()) {
            var section = new JiraIssuesPanel(project, filter, logIssue, refreshIssues);
            sections.add(section);
            dashboard.add(section);
        }
        var scroll = new JBScrollPane(dashboard);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        var issuesTab = manager.getFactory().createContent(scroll, text("dashboard.title"), false);
        manager.addContent(issuesTab);
        manager.addContentManagerListener(new ContentManagerListener() {
            @Override
            public void selectionChanged(ContentManagerEvent event) {
                if (manager.getSelectedContent() == issuesTab) {
                    refreshIssues.run();
                }
            }
        });
        syncProgress.run();
    }
}
