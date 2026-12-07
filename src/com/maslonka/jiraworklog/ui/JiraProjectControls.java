package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraProjectControls extends JPanel {
    private static final String LABEL = "dashboard.project.key";
    private static final String KEY = "jira.worklog.tracker.issue.project";
    private final JTextField projectKey = new JTextField(10);
    private final transient ProjectIssueFilters filters;

    JiraProjectControls(Project project, JiraIssuesTable table, JiraIssuesTableModel model, Runnable refresh, Runnable clear) {
        super(new CommandRow());
        setOpaque(false);
        projectKey.setText(project == null ? "" : PropertiesComponent.getInstance(project).getValue(KEY, ""));
        projectKey.setToolTipText(text(LABEL));
        projectKey.putClientProperty("JTextField.placeholderText", text(LABEL));
        projectKey.getAccessibleContext().setAccessibleName(text(LABEL));
        var search = new JButton(AllIcons.Actions.Search);
        search.setToolTipText(text("search"));
        search.getAccessibleContext().setAccessibleName(text("search"));
        search.addActionListener(_ -> refresh.run());
        projectKey.addActionListener(_ -> refresh.run());
        projectKey.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { clear.run(); }
            @Override public void removeUpdate(DocumentEvent event) { clear.run(); }
            @Override public void changedUpdate(DocumentEvent event) { clear.run(); }
        });
        add(projectKey);
        add(search);
        filters = new ProjectIssueFilters(table, model, model::issueAt, refresh);
        filters.addTo(this);
    }

    String key() { return projectKey.getText(); }
    void save(Project project) { PropertiesComponent.getInstance(project).setValue(KEY, key().strip()); }
    void show(List<DashboardIssue> issues) { filters.updateOptions(issues); }
}
