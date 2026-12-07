package com.maslonka.jiraworklog.ui;

import javax.swing.DefaultListCellRenderer;
import java.awt.Font;

final class IssuePickerRenderer extends DefaultListCellRenderer {
    @Override public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list,
            Object value, int index, boolean selected, boolean focus) {
        var cell = (javax.swing.JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
        cell.putClientProperty("html.disable", true);
        if (value instanceof IssuePickerRow row && row.issue() == null) {
            cell.setFont(list.getFont().deriveFont(Font.BOLD));
        }
        return cell;
    }
}
