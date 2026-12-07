package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueActivityTable {
    private IssueActivityTable() {}

    static JComponent tableOrMessage(boolean available, Object[][] rows, String... columns) {
        if (rows.length == 0) return new JBLabel(text(!available ? "issue.worklog.unavailable" : "no.entries"),
                SwingConstants.CENTER);
        var labels = java.util.Arrays.stream(columns).map(com.maslonka.jiraworklog.i18n.Texts::text).toArray(String[]::new);
        var table = new JBTable(new DefaultTableModel(rows, labels) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        var renderer = new javax.swing.table.DefaultTableCellRenderer();
        renderer.putClientProperty("html.disable", true);
        table.setDefaultRenderer(Object.class, renderer);
        table.setShowGrid(false);
        table.setRowHeight(JBUI.scale(24));
        return new JBScrollPane(table);
    }

}
