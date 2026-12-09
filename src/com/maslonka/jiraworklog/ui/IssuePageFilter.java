package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.util.function.IntFunction;
import java.util.function.Predicate;

final class IssuePageFilter {
    private IssuePageFilter() {}

    static Runnable bind(JTable table, TableModel model, IntFunction<DashboardIssue> issueAt,
                     Predicate<DashboardIssue> matches) {
        var sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        return () -> sorter.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                return matches.test(issueAt.apply(entry.getIdentifier()));
            }
        });
    }
}
