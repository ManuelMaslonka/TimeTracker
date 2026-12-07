package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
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
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;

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

    JiraIssuesPanel(Project project, Filter filter, BiConsumer<String, DashboardIssue> showIssue) {
        super(new BorderLayout());
        this.project = project;
        this.filter = filter;
        setOpaque(false);
        setBorder(JBUI.Borders.empty(5, 6));
        var surface = new IssueSurface(new BorderLayout(0, JBUI.scale(5)));
        surface.setBorder(JBUI.Borders.empty(10));
        add(surface, BorderLayout.CENTER);
        var heading = new JBLabel(filter.toString());
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD));
        var header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        surface.add(header, BorderLayout.NORTH);
        if (filter == Filter.PROJECT) {
            projectKey.setText(project == null ? "" : PropertiesComponent.getInstance(project).getValue(PROJECT_KEY, ""));
            projectKey.setToolTipText(text("dashboard.project.key"));
            projectKey.putClientProperty("JTextField.placeholderText", text("dashboard.project.key"));
            projectKey.getAccessibleContext().setAccessibleName(text("dashboard.project.key"));
            var search = new JButton(text("search"));
            search.addActionListener(event -> refresh());
            var commands = new JPanel(new CommandRow());
            commands.add(projectKey);
            commands.add(search);
            commands.setOpaque(false);
            header.add(commands, BorderLayout.CENTER);
        }
        var scroll = new JBScrollPane(table);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.setColumnHeaderView(table.getTableHeader());
        surface.add(scroll, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(JBUI.Borders.empty(4, 0, 0, 0));
        status.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        footer.add(status, BorderLayout.CENTER);
        footer.add(next, BorderLayout.EAST);
        footer.setOpaque(false);
        surface.add(footer, BorderLayout.SOUTH);

        table.setRowHeight(JBUI.scale(30));
        table.setShowGrid(false);
        table.getEmptyText().setText("");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getAccessibleContext().setAccessibleName(filter.toString());
        table.getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(110));
        table.getColumnModel().getColumn(0).setMinWidth(JBUI.scale(84));
        table.getColumnModel().getColumn(1).setPreferredWidth(JBUI.scale(320));
        table.getColumnModel().getColumn(2).setPreferredWidth(JBUI.scale(116));
        table.setDefaultRenderer(Object.class, new IssueCellRenderer());
        Runnable showSelected = () -> {
            int row = table.getSelectedRow();
            if (row >= 0 && loadedSite != null && Objects.equals(loadedSite, JiraConnection.configuredSite())) {
                showIssue.accept(loadedSite, model.issues.get(table.convertRowIndexToModel(row)));
            }
        };
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1
                        && table.rowAtPoint(event.getPoint()) >= 0) showSelected.run();
            }
        });
        String openDetail = "openIssueDetail";
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), openDetail);
        table.getActionMap().put(openDetail, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { showSelected.run(); }
        });
        replaceIssues(List.of());
        next.setVisible(false);
        projectKey.addActionListener(event -> refresh());
        projectKey.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { clearProjectResults(); }
            @Override public void removeUpdate(DocumentEvent event) { clearProjectResults(); }
            @Override public void changedUpdate(DocumentEvent event) { clearProjectResults(); }
        });
        next.addActionListener(event -> load(nextToken));
    }

    ListSelectionModel selectionModel() {
        return table.getSelectionModel();
    }

    static void linkSelections(List<ListSelectionModel> models) {
        for (var selected : models) {
            selected.addListSelectionListener(event -> {
                if (event.getValueIsAdjusting() || selected.isSelectionEmpty()) return;
                for (var other : models) {
                    if (other != selected) other.clearSelection();
                }
            });
        }
    }

    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private void replaceIssues(List<DashboardIssue> issues) {
        model.issues = issues;
        model.fireTableDataChanged();
        table.setPreferredScrollableViewportSize(new Dimension(JBUI.scale(380),
                Math.min(issues.size(), 6) * table.getRowHeight()));
        revalidate();
    }

    private void clearProjectResults() {
        request++;
        clearResults();
        status.setText(text("dashboard.project.hint"));
    }

    private void clearResults() {
        nextToken = null;
        next.setVisible(false);
        status.setVisible(true);
        replaceIssues(List.of());
    }

    void refresh() {
        clearResults();
        if (filter == Filter.PROJECT && projectKey.getText().isBlank()) {
            status.setText(text("dashboard.project.hint"));
            return;
        }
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
        status.setVisible(true);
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
                    replaceIssues(result.issues());
                    nextToken = result.nextToken();
                    status.setText(result.issues().isEmpty() ? text("dashboard.empty") : "");
                    status.setVisible(result.issues().isEmpty());
                }
                next.setVisible(nextToken != null);
                next.setEnabled(nextToken != null);
            });
        });
    }

    private static final class IssueTableModel extends AbstractTableModel {
        private final String[] columns = {"dashboard.key", "summary", "status"};
        private List<DashboardIssue> issues = List.of();

        @Override public int getRowCount() { return issues.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return text(columns[column]); }
        @Override public Object getValueAt(int row, int column) {
            var issue = issues.get(row);
            return switch (column) {
                case 0 -> issue.key();
                case 1 -> issue.summary();
                case 2 -> issue.status();
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }

    private final class IssueCellRenderer extends DefaultTableCellRenderer {
        IssueCellRenderer() {
            putClientProperty("html.disable", true);
        }

        @Override public java.awt.Component getTableCellRendererComponent(JTable source, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(source, value, selected, focus, row, column);
            int kind = source.convertColumnIndexToModel(column);
            if (!focus) setBorder(JBUI.Borders.empty(0, 7));
            setFont(source.getFont().deriveFont(kind == 0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
            setForeground(selected ? source.getSelectionForeground() : kind == 0
                    ? JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA))
                    : source.getForeground());
            var issue = model.issues.get(source.convertRowIndexToModel(row));
            String estimate = issue.remainingSeconds() == null ? "" : " · " + text("dashboard.estimate") + ": "
                    + new WorklogDuration(issue.remainingSeconds()).exact();
            setToolTipText(issue.key() + " · " + issue.summary() + " · " + issue.type()
                    + " · " + issue.priority() + " · " + issue.status() + estimate);
            return this;
        }
    }
}
