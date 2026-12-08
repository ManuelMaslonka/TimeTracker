package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import javax.swing.*;
import java.util.function.Consumer;

final class IssueEpicChildrenTable {
    private IssueEpicChildrenTable() {}

    static JBScrollPane create(List<IssueReference> children, Consumer<IssueReference> navigate) {
        var table = new JBTable(IssueEpicChildRows.model(children));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getAccessibleContext().setAccessibleName(text("issue.connections.children"));
        table.getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(90));
        table.getColumnModel().getColumn(1).setPreferredWidth(JBUI.scale(210));
        table.getColumnModel().getColumn(2).setPreferredWidth(JBUI.scale(80));
        var renderer = new javax.swing.table.DefaultTableCellRenderer();
        renderer.putClientProperty("html.disable", true);
        table.setDefaultRenderer(Object.class, renderer);
        Runnable openSelected = () -> {
            if (table.getSelectedRow() >= 0) navigate.accept(children.get(table.convertRowIndexToModel(table.getSelectedRow())));
        };
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && table.rowAtPoint(event.getPoint()) >= 0) {
                    openSelected.run();
                }
            }
        });
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "openChild");
        table.getActionMap().put("openChild", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { openSelected.run(); }
        });
        var scroll = new JBScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(JBUI.scale(360),
                Math.min(children.size(), 6) * table.getRowHeight() + table.getTableHeader().getPreferredSize().height + 4));
        return scroll;
    }
}
