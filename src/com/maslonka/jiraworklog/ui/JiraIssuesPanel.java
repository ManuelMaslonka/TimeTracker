package com.maslonka.jiraworklog.ui;

import com.intellij.ide.BrowserUtil;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssuePage;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesPanel extends JPanel {
    private static final String PROJECT_KEY = "jira.worklog.tracker.issue.project";
    private static final String ASSIGNED = "assignee = currentUser()";

    enum Filter {
        ACTIVE("dashboard.active", ASSIGNED + " AND sprint in openSprints()"),
        FUTURE("dashboard.future", ASSIGNED + " AND sprint in futureSprints()"),
        WATCHED("dashboard.watched", "watcher = currentUser()"),
        PROJECT("dashboard.project", ASSIGNED);

        private final String label;
        private final String query;

        Filter(String label, String query) {
            this.label = label;
            this.query = query;
        }

        @Override public String toString() { return text(label); }

        String jql(String input) {
            String condition = query;
            if (this == PROJECT) {
                String key = input.strip().toUpperCase(Locale.ROOT);
                if (!key.matches("[A-Z][A-Z0-9_]{0,49}")) {
                    throw new IllegalArgumentException(text("dashboard.project.invalid"));
                }
                condition += " AND project = \"" + key + "\"";
            }
            return condition + " ORDER BY updated DESC, key ASC";
        }
    }

    private final Project project;
    private final Filter filter;
    private final JTextField projectKey = new JTextField(10);
    private final JButton next = new JButton(text("dashboard.more"));
    private final JBLabel status = new JBLabel(" ");
    private final IssueTableModel model = new IssueTableModel();
    private final JBTable table = new JBTable(model);
    private String nextToken;
    private String loadedSite;
    private int request;

    JiraIssuesPanel(Project project, Filter filter, Consumer<String> logIssue, Runnable refreshAll) {
        super(new BorderLayout());
        this.project = project;
        this.filter = filter;
        setBorder(BorderFactory.createCompoundBorder(JBUI.Borders.empty(4, 8),
                BorderFactory.createTitledBorder(filter.toString())));
        if (filter == Filter.PROJECT) {
            projectKey.setText(PropertiesComponent.getInstance(project).getValue(PROJECT_KEY, ""));
            projectKey.setToolTipText(text("dashboard.project.key"));
            projectKey.putClientProperty("JTextField.placeholderText", text("dashboard.project.key"));
            projectKey.getAccessibleContext().setAccessibleName(text("dashboard.project.key"));
        }
        JButton refresh = new JButton(text("refresh"));
        JButton open = new JButton(text("dashboard.open"));
        JButton log = new JButton(text("log.time.label"));
        JButton changeStatus = new JButton(text("dashboard.change.status"));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING));
        if (filter == Filter.PROJECT) {
            toolbar.add(projectKey);
        }
        for (var control : List.of(refresh, open, log, changeStatus)) {
            toolbar.add(control);
        }
        add(toolbar, BorderLayout.NORTH);
        add(new JBScrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.CENTER);
        footer.add(next, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(340);
        table.getAccessibleContext().setAccessibleName(text("dashboard.title"));
        model.addTableModelListener(event -> updateTableHeight());
        updateTableHeight();
        table.getSelectionModel().addListSelectionListener(event -> {
            open.setEnabled(table.getSelectedRow() >= 0);
            log.setEnabled(table.getSelectedRow() >= 0);
            changeStatus.setEnabled(table.getSelectedRow() >= 0);
        });
        open.setEnabled(false);
        log.setEnabled(false);
        changeStatus.setEnabled(false);
        next.setEnabled(false);
        open.addActionListener(event -> {
            var issue = selectedIssue();
            if (issue != null && loadedSite != null) {
                BrowserUtil.browse(loadedSite + "/browse/" + issue.key());
            }
        });
        log.addActionListener(event -> {
            var issue = selectedIssue();
            if (issue != null && Objects.equals(loadedSite, JiraConnection.configuredSite())) {
                logIssue.accept(issue.key());
            }
        });
        changeStatus.addActionListener(event -> {
            var issue = selectedIssue();
            if (issue != null && loadedSite != null && Objects.equals(loadedSite, JiraConnection.configuredSite())) {
                JiraStatusDialog.open(project, loadedSite, issue, refreshAll);
            }
        });
        projectKey.addActionListener(event -> refresh());
        projectKey.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { clearProjectResults(); }
            @Override public void removeUpdate(DocumentEvent event) { clearProjectResults(); }
            @Override public void changedUpdate(DocumentEvent event) { clearProjectResults(); }
        });
        refresh.addActionListener(event -> refresh());
        next.addActionListener(event -> load(nextToken));
    }

    private void updateTableHeight() {
        int rows = Math.max(1, Math.min(model.getRowCount(), 6));
        table.setPreferredScrollableViewportSize(new Dimension(JBUI.scale(520), rows * table.getRowHeight()));
        revalidate();
    }

    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private DashboardIssue selectedIssue() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.issues.get(table.convertRowIndexToModel(row));
    }

    private void clearProjectResults() {
        request++;
        clearResults();
        status.setText(text("dashboard.project.hint"));
    }

    private void clearResults() {
        nextToken = null;
        next.setEnabled(false);
        model.replace(List.of());
    }

    void refresh() {
        clearResults();
        load(null);
    }

    private void load(String token) {
        int current = ++request;
        String site = JiraConnection.configuredSite();
        if (site == null) {
            status.setText(text("connect.to.jira.first"));
            return;
        }
        String jql;
        try {
            jql = filter.jql(projectKey.getText());
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
            return;
        }
        if (filter == Filter.PROJECT) {
            PropertiesComponent.getInstance(project).setValue(PROJECT_KEY, projectKey.getText().strip());
        }
        next.setEnabled(false);
        status.setText(text("searching.jira.issues"));
        var app = ApplicationManager.getApplication();
        app.executeOnPooledThread(() -> {
            IssuePage page = null;
            String error = null;
            try {
                var jira = JiraConnection.connect(site);
                if (jira != null) {
                    page = jira.dashboardIssues(jql, token);
                } else {
                    error = text("connect.to.jira.first");
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                error = text("dashboard.error");
            } catch (IOException | RuntimeException ex) {
                error = text("dashboard.error");
            }
            IssuePage result = page;
            String message = error;
            app.invokeLater(() -> {
                if (project.isDisposed() || current != request || !Objects.equals(site, JiraConnection.configuredSite())) {
                    return;
                }
                if (result == null) {
                    status.setText(message);
                } else {
                    loadedSite = site;
                    model.replace(result.issues());
                    nextToken = result.nextToken();
                    status.setText(model.issues.isEmpty() ? text("dashboard.empty")
                            : text("dashboard.rows") + model.issues.size());
                }
                next.setEnabled(nextToken != null);
            });
        });
    }

    private static final class IssueTableModel extends AbstractTableModel {
        private final String[] columns = {"dashboard.key", "summary", "dashboard.type", "dashboard.priority",
                "status", "dashboard.estimate"};
        private List<DashboardIssue> issues = List.of();

        void replace(List<DashboardIssue> rows) {
            issues = rows;
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return issues.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return text(columns[column]); }

        @Override public Object getValueAt(int row, int column) {
            var issue = issues.get(row);
            return switch (column) {
                case 0 -> issue.key();
                case 1 -> issue.summary();
                case 2 -> issue.type();
                case 3 -> issue.priority();
                case 4 -> issue.status();
                case 5 -> issue.remainingSeconds() == null ? "—" : new WorklogDuration(issue.remainingSeconds()).exact();
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
