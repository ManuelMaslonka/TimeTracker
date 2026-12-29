package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JComponent;
import java.awt.BorderLayout;

final class JiraIssuesSurface {
    private JiraIssuesSurface() {}

    static JPanel create(JiraIssuesTable table, JiraIssuesFilter filter, JComponent controls, JComponent footer) {
        var surface = new JPanel(new BorderLayout(0, JBUI.scale(3)));
        surface.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, com.intellij.ui.JBColor.border()),
                JBUI.Borders.empty(5, 8, 2, 8)));
        var heading = heading(filter);
        if (controls != null) heading.add(controls, BorderLayout.CENTER);
        surface.add(heading, BorderLayout.NORTH);
        var scroll = new JBScrollPane(table);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.setColumnHeaderView(table.getTableHeader());
        surface.add(scroll, BorderLayout.CENTER);
        surface.add(footer, BorderLayout.SOUTH);
        return surface;
    }

    private static JPanel heading(JiraIssuesFilter filter) {
        var heading = new JBLabel(filter.toString());
        heading.setIcon(switch (filter) {
            case ACTIVE -> AllIcons.Actions.Forward;
            case FUTURE -> AllIcons.General.History;
            case WATCHED -> AllIcons.Nodes.Favorite;
            case PROJECT -> AllIcons.Nodes.Project;
        });
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD));
        var header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        return header;
    }
}
