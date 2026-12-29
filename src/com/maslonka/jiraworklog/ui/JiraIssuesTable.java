package com.maslonka.jiraworklog.ui;

import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import java.util.List;
import java.awt.Dimension;

final class JiraIssuesTable extends JBTable {
    private final JiraIssuesTableModel model;

    JiraIssuesTable(JiraIssuesTableModel model, JiraIssuesFilter filter) {
        super(model);
        this.model = model;
        setRowHeight(Math.max(JBUI.scale(26), getFontMetrics(getFont()).getHeight() + JBUI.scale(6)));
        setIntercellSpacing(new Dimension());
        setShowGrid(false);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getAccessibleContext().setAccessibleName(filter.toString());
        getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(110));
        getColumnModel().getColumn(0).setMinWidth(JBUI.scale(84));
        getColumnModel().getColumn(1).setPreferredWidth(JBUI.scale(320));
        getColumnModel().getColumn(2).setPreferredWidth(JBUI.scale(116));
        setDefaultRenderer(Object.class, new JiraIssuesCellRenderer(model));
    }

    void onOpen(Runnable showSelected) {
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1
                        && rowAtPoint(event.getPoint()) >= 0) showSelected.run();
            }
        });
        String openDetail = "openIssueDetail";
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), openDetail);
        getActionMap().put(openDetail, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { showSelected.run(); }
        });
    }

    void replace(List<DashboardIssue> issues) {
        model.replace(issues);
        setPreferredScrollableViewportSize(new Dimension(JBUI.scale(380),
                Math.min(issues.size(), 6) * getRowHeight()));
    }
}
