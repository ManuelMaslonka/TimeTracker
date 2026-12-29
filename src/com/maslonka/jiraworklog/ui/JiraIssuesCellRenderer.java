package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogDuration;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesCellRenderer extends DefaultTableCellRenderer {
    private final JiraIssuesTableModel model;

    JiraIssuesCellRenderer(JiraIssuesTableModel model) {
        this.model = model;
        putClientProperty("html.disable", true);
    }

    @Override public java.awt.Component getTableCellRendererComponent(JTable source, Object value,
            boolean selected, boolean focus, int row, int column) {
        super.getTableCellRendererComponent(source, value, selected, focus, row, column);
        int kind = source.convertColumnIndexToModel(column);
        if (!focus) setBorder(JBUI.Borders.empty(0, 7));
        var issue = model.issueAt(source.convertRowIndexToModel(row));
        setIcon(switch (kind) {
            case 0 -> JiraIssueIcons.type(issue.type());
            case 2 -> issue.status().isBlank() ? null : JiraIssueIcons.STATUS;
            default -> null;
        });
        setFont(source.getFont().deriveFont(kind == 0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
        var foreground = kind == 0
                ? JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA))
                : kind == 2 ? JBColor.namedColor("Label.infoForeground", JBColor.GRAY) : source.getForeground();
        setForeground(selected ? source.getSelectionForeground() : foreground);
        String estimate = issue.remainingSeconds() == null ? "" : " · " + text("dashboard.estimate") + ": "
                + new WorklogDuration(issue.remainingSeconds()).exact();
        setToolTipText(issue.key() + " · " + issue.summary() + " · " + issue.type()
                + " · " + issue.priority() + " · " + issue.status() + estimate);
        return this;
    }
}
