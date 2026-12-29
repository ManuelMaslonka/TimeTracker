package com.maslonka.jiraworklog.ui;

import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import java.util.List;
import java.awt.Dimension;

final class JiraIssuesTable extends JBTable {
    private final JiraIssuesTableModel model;
    private java.util.function.Predicate<DashboardIssue> search = _ -> true;
    private final Runnable refilter;

    private java.util.function.Predicate<DashboardIssue> projectFilter = _ -> true;

    void projectFilter(java.util.function.Predicate<DashboardIssue> matches) {
        projectFilter = matches;
        refilter.run();
    }

    void search(java.util.function.Predicate<DashboardIssue> matches) {
        search = matches;
        refilter.run();
    }


    java.util.stream.Stream<String> statuses() {
        return java.util.stream.IntStream.range(0, model.getRowCount()).mapToObj(i -> model.issueAt(i).status());
    }

    JiraIssuesTable(JiraIssuesTableModel model, JiraIssuesFilter filter) {
        super(model);
        this.model = model;
        refilter = IssuePageFilter.bind(this, model, model::issueAt, issue -> search.test(issue) && projectFilter.test(issue));
        setRowHeight(Math.max(JBUI.scale(46), 2 * getFontMetrics(getFont()).getHeight() + JBUI.scale(9)));
        setIntercellSpacing(new Dimension());
        setShowGrid(false);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getAccessibleContext().setAccessibleName(filter.toString());
        setTableHeader(null);
        removeColumn(getColumnModel().getColumn(2));
        removeColumn(getColumnModel().getColumn(1));
        setBackground(TimelineColors.SURFACE);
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
