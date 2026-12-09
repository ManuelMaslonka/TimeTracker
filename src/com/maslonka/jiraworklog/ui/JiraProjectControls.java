package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBTextField;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraProjectControls extends JPanel {
    private static final String LABEL = "dashboard.issue.key";
    private final JBTextField issueKey = new JBTextField(23);
    private final transient ProjectIssueFilters filters;

    JiraProjectControls(JiraIssuesTable table, JiraIssuesTableModel model, Runnable refresh, Runnable clear) {
        super(new CommandRow());
        setOpaque(false);
        issueKey.setToolTipText(text(LABEL));
        issueKey.getEmptyText().setText(text(LABEL));
        issueKey.getAccessibleContext().setAccessibleName(text(LABEL));
        var search = PluginButtons.button(AllIcons.Actions.Search);
        search.setToolTipText(text("search"));
        search.getAccessibleContext().setAccessibleName(text("search"));
        search.addActionListener(_ -> refresh.run());
        issueKey.addActionListener(_ -> refresh.run());
        issueKey.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { clear.run(); }
            @Override public void removeUpdate(DocumentEvent event) { clear.run(); }
            @Override public void changedUpdate(DocumentEvent event) { clear.run(); }
        });
        add(issueKey);
        add(search);
        filters = new ProjectIssueFilters(table, model, model::issueAt, () -> { issueKey.setText(""); refresh.run(); }, refresh);
        filters.addTo(this);
    }

    boolean mine() { return filters.mine(); }
    void clearFilters() { filters.clear(); }
    String key() { return issueKey.getText(); }
    void show(List<DashboardIssue> issues) { filters.updateOptions(issues); }
}
