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
import javax.swing.JButton;
import java.awt.BorderLayout;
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
        var sections = new ArrayList<JiraIssuesPanel>();
        Runnable refreshIssues = () -> sections.forEach(JiraIssuesPanel::refresh);
        var timesheetDetail = new JiraIssueDetailPanel(project, refreshIssues, worklog::refreshAfterIssueWorklog);
        var timesheetSplit = new IssueSplitPane(worklog, timesheetDetail);
        timesheetDetail.onClose(timesheetSplit::closeDetail);
        worklog.onOpenIssue(issue -> {
            String site = JiraConnection.configuredSite();
            if (site == null) return;
            timesheetSplit.showDetail();
            timesheetDetail.open(site, new com.maslonka.jiraworklog.infrastructure.JiraWorklogs.DashboardIssue(
                    issue.key(), issue.summary(), "", "", "", null));
        });
        var worklogTab = manager.getFactory().createContent(timesheetSplit, text("timesheet"), false);
        manager.addContent(worklogTab);
        Consumer<String> logIssue = key -> {
            manager.setSelectedContent(worklogTab);
            worklog.logForTask(key);
        };
        progress.onLogTime(logIssue);
        var dashboard = new JPanel();
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));
        var detail = new JiraIssueDetailPanel(project, refreshIssues, worklog::refreshAfterIssueWorklog);
        var scroll = new JBScrollPane(dashboard);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        var split = new IssueSplitPane(scroll, detail);
        for (var filter : JiraIssuesPanel.Filter.values()) {
            var section = new JiraIssuesPanel(project, filter, (site, issue) -> {
                split.showDetail();
                detail.open(site, issue);
            });
            sections.add(section);
            dashboard.add(section);
        }
        var issueSelections = sections.stream().map(JiraIssuesPanel::selectionModel).toList();
        JiraIssuesPanel.linkSelections(issueSelections);
        detail.onClose(() -> {
            issueSelections.forEach(javax.swing.ListSelectionModel::clearSelection);
            split.closeDetail();
        });
        var toolbar = new JPanel(new CommandRow());
        var reload = new JButton(text("refresh"));
        reload.addActionListener(event -> refreshIssues.run());
        toolbar.add(reload);
        var placement = new javax.swing.JComboBox<>(IssueSplitPane.Placement.values());
        var placementLabel = new javax.swing.JLabel(text("issue.layout.label"));
        placementLabel.setLabelFor(placement);
        var preferences = com.intellij.ide.util.PropertiesComponent.getInstance();
        String placementKey = "jira.worklog.tracker.issue.layout";
        for (var option : IssueSplitPane.Placement.values()) {
            if (option.name().equals(preferences.getValue(placementKey))) placement.setSelectedItem(option);
        }
        var initialPlacement = (IssueSplitPane.Placement) placement.getSelectedItem();
        split.setPlacement(initialPlacement);
        timesheetSplit.setPlacement(initialPlacement);
        placement.addActionListener(event -> {
            var selected = (IssueSplitPane.Placement) placement.getSelectedItem();
            split.setPlacement(selected);
            timesheetSplit.setPlacement(selected);
            preferences.setValue(placementKey, selected.name());
        });
        toolbar.add(placementLabel);
        toolbar.add(placement);
        var issuesView = new JPanel(new BorderLayout());
        issuesView.add(toolbar, BorderLayout.NORTH);
        issuesView.add(split, BorderLayout.CENTER);
        var issuesTab = manager.getFactory().createContent(issuesView, text("dashboard.title"), false);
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
