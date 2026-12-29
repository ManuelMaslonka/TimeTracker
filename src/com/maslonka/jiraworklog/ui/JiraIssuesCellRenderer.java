package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogDuration;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesCellRenderer extends JPanel implements TableCellRenderer {
    private final JiraIssuesTableModel model;
    private final JLabel icon = new JLabel();
    private final JLabel key = new JLabel();
    private final JLabel summary = new JLabel();
    private final Look.Pill status = new Look.Pill();

    JiraIssuesCellRenderer(JiraIssuesTableModel model) {
        super(new BorderLayout(JBUI.scale(9), 0));
        this.model = model;
        var lines = new JPanel(new GridLayout(2, 1));
        lines.setOpaque(false);
        for (var label : new JLabel[]{key, summary}) label.putClientProperty("html.disable", true);
        lines.add(key);
        lines.add(summary);
        key.setForeground(Look.KEY);
        summary.setForeground(Look.TEXT);
        key.setFont(key.getFont().deriveFont(Font.BOLD, key.getFont().getSize2D() * .86f));
        var badge = new JPanel(new GridBagLayout());
        badge.setOpaque(false);
        badge.add(status);
        add(icon, BorderLayout.WEST);
        add(lines, BorderLayout.CENTER);
        add(badge, BorderLayout.EAST);
    }

    @Override public Component getTableCellRendererComponent(JTable source, Object value,
            boolean selected, boolean focus, int row, int column) {
        var issue = model.issueAt(source.convertRowIndexToModel(row));
        icon.setIcon(JiraIssueIcons.type(issue.type()));
        key.setText(issue.key());
        summary.setText(issue.summary());
        status.setText(issue.status());
        status.category(issue.statusCategory());
        status.setVisible(!issue.status().isBlank());
        status.setPreferredSize(null);
        var size = status.getPreferredSize();
        size.width = Math.min(size.width, Math.max(JBUI.scale(48), source.getWidth() * 2 / 5));
        status.setPreferredSize(size);
        setBackground(selected ? Look.SELECTED : TimelineColors.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(focus ? BorderFactory.createLineBorder(Look.KEY)
                : BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID), JBUI.Borders.empty(4, 10)));
        String estimate = issue.remainingSeconds() == null ? "" : " · " + text("dashboard.estimate") + ": "
                + new WorklogDuration(issue.remainingSeconds()).exact();
        setToolTipText(issue.key() + " · " + issue.summary() + " · " + issue.type()
                + " · " + issue.priority() + " · " + issue.status() + estimate);
        getAccessibleContext().setAccessibleName(getToolTipText());
        return this;
    }
}
