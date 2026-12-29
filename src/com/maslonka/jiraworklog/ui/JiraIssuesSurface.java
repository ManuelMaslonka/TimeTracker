package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;

final class JiraIssuesSurface {
    private JiraIssuesSurface() {}

    static JPanel create(JiraIssuesTable table, JiraIssuesFilter filter, JComponent controls, JComponent footer) {
        var surface = new Look.Box(new BorderLayout(), TimelineColors.SURFACE);
        surface.setBorder(JBUI.Borders.empty(1));
        var heading = new JBLabel(filter.toString());
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        heading.setForeground(Look.TEXT);
        var count = new JBLabel("0");
        count.setForeground(Look.MUTED);
        count.setFont(Look.small(count.getFont()).deriveFont(Font.BOLD));
        Runnable update = () -> count.setText(Integer.toString(table.getRowCount()));
        table.getRowSorter().addRowSorterListener(_ -> update.run());
        // The table learns about new rows after this listener.
        table.getModel().addTableModelListener(_ -> javax.swing.SwingUtilities.invokeLater(update));
        var title = new JPanel(new BorderLayout());
        title.setBackground(TimelineColors.PANEL);
        title.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID),
                JBUI.Borders.empty(8, 10)));
        title.add(heading, BorderLayout.CENTER);
        title.add(count, BorderLayout.EAST);
        var top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        if (controls != null) {
            controls.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID),
                    JBUI.Borders.empty(3, 3)));
            top.add(controls, BorderLayout.CENTER);
        }
        surface.add(top, BorderLayout.NORTH);
        var scroll = new JBScrollPane(table);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.getViewport().setBackground(TimelineColors.SURFACE);
        surface.add(scroll, BorderLayout.CENTER);
        surface.add(footer, BorderLayout.SOUTH);
        return surface;
    }
}
