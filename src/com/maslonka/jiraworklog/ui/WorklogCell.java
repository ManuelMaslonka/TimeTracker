package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

final class WorklogCell extends DefaultTableCellRenderer {
    private final Color today = new JBColor(0xEDF5FF, 0x233349);
    private final Color weekend = new JBColor(0xF5F6F8, 0x282B30);
    private final Color totals = new JBColor(0xEDF1F6, 0x2C333D);
    private final Color alternate = new JBColor(0xF8F9FB, 0x202327);
    private final javax.swing.border.Border padding = JBUI.Borders.empty(0, 9);

    private final WorklogTableModel worklogs;
    private final transient WorklogCellHover hover;

    WorklogCell(WorklogTableModel worklogs, WorklogCellHover hover) {
        this.worklogs = worklogs;
        this.hover = hover;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
        boolean emphasized = column == 0 || WorklogColumn.isTotal(worklogs, column) || WorklogColumn.isToday(worklogs, column) && !"".equals(value);
        cell.setFont(table.getFont().deriveFont(emphasized ? Font.BOLD : Font.PLAIN));
        cell.setHorizontalAlignment(column >= 2 ? TRAILING : LEADING);
        cell.setBorder(focus ? BorderFactory.createCompoundBorder(cell.getBorder(), padding) : padding);
        if (!selected) {
            cell.setForeground(table.getForeground());
            cell.setBackground(background(table, row, column));
        }
        WorklogCellText.render(cell, value, selected, column, hover.visibleAt(row, column), () -> worklogs.durationAt(row, column).exact());
        WorklogPendingBorder.decorateCell(table, worklogs, cell, row, column);
        return cell;
    }

    private Color background(JTable table, int row, int column) {
        if (WorklogColumn.isTotal(worklogs, column)) return totals;
        if (WorklogColumn.isToday(worklogs, column)) {
            return today;
        }
        if (WorklogColumn.isWeekend(worklogs, column)) {
            return weekend;
        }
        return row % 2 == 0 ? table.getBackground() : alternate;
    }
}
