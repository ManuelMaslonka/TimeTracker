package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressTable extends JBTable {
    ProgressTable(ProgressTableModel model) {
        super(model);
        setRowHeight(JBUI.scale(28));
        setShowGrid(false);
        setIntercellSpacing(new java.awt.Dimension());
        getTableHeader().setReorderingAllowed(false);
        getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(136));
        var heading = new DefaultTableCellRenderer();
        heading.setBorder(JBUI.Borders.empty(5, 6));
        heading.setBackground(new JBColor(0xEEF0F3, 0x25282C));
        heading.setForeground(JBColor.foreground());
        getTableHeader().setDefaultRenderer(heading);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getAccessibleContext().setAccessibleName(text("local.tasks"));
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                if (!selected && (column == 1 || column == 2)) {
                    cell.setForeground(switch (model.rowAt(row).state().progressTone()) {
                        case COMPLETE -> new JBColor(0x17623C, 0x7BD5A6);
                        case ACTIVE -> new JBColor(0x235DB0, 0x8CB9FA);
                        case WAITING -> new JBColor(0x805600, 0xE9BE69);
                        case BLOCKED -> new JBColor(0xA62332, 0xFA8892);
                    });
                }
                return cell;
            }
        });

    }
}
