package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import javax.swing.table.AbstractTableModel;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesTableModel extends AbstractTableModel {
    private final String[] columns = {"dashboard.key", "summary", "status"};
    private transient List<DashboardIssue> issues = List.of();

    DashboardIssue issueAt(int row) { return issues.get(row); }
    void replace(List<DashboardIssue> issues) {
        this.issues = issues;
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
            case 2 -> issue.status();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
