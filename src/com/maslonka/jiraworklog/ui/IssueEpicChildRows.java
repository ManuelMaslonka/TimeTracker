package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueEpicChildRows {
    private IssueEpicChildRows() {}

    static javax.swing.table.TableModel model(List<IssueReference> children) {
        return new javax.swing.table.AbstractTableModel() {
            private final String[] columns = {"dashboard.key", "summary", "status"};
            @Override public int getRowCount() { return children.size(); }
            @Override public int getColumnCount() { return columns.length; }
            @Override public String getColumnName(int column) { return text(columns[column]); }
            @Override public Object getValueAt(int row, int column) {
                var child = children.get(row);
                return switch (column) {
                    case 0 -> child.key();
                    case 1 -> child.summary();
                    default -> child.status();
                };
            }
        };
    }
}
