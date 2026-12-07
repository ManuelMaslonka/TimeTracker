package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.JBColor;

import javax.swing.JLabel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogCellText {
    private WorklogCellText() {}

    static void render(JLabel cell, Object value, boolean selected, int column, boolean addVisible, java.util.function.Supplier<String> duration) {
        cell.setIcon(null);
        if (column == 0) {
            cell.setIcon(AllIcons.FileTypes.Text);
            if (!selected) cell.setForeground(JBColor.namedColor("Link.activeForeground",
                    new JBColor(0x1750AB, 0x7AA7FA)));
            cell.setToolTipText(text("issue.detail.details") + " · " + value);
        } else if (column == 1) {
            cell.setToolTipText(value.toString());
        } else if (addVisible) {
            cell.setIcon(AllIcons.General.InlineAdd);
            cell.setToolTipText(text("log.time.label"));
        } else if (column >= 2 && value instanceof String hours && !hours.isEmpty()) {
            cell.setToolTipText(duration.get());
        } else {
            cell.setToolTipText(null);
        }
    }

}
