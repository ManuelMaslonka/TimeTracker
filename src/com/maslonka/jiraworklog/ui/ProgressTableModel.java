package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.TaskState;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;

import javax.swing.table.AbstractTableModel;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressTableModel extends AbstractTableModel {
    private final String[] columns = {text("issue"), text("phase"), text("steps"), text("current.step")};
    private transient List<LocalTaskFolder.Row> rows = List.of();

    LocalTaskFolder.Row rowAt(int row) { return rows.get(row); }

    void setRows(List<LocalTaskFolder.Row> rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }

    @Override
    public Object getValueAt(int row, int column) {
        TaskState state = rows.get(row).state();
        return switch (column) {
            case 0 -> state.key();
            case 1 -> state.phase();
            case 2 -> state.progress();
            case 3 -> state.currentStep();
            default -> throw new IllegalArgumentException("Unknown column " + column);
        };
    }
}
