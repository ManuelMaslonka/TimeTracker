package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.util.Locale;
import java.util.function.IntFunction;
import java.util.function.Predicate;

final class IssuePageFilter {
    private IssuePageFilter() {}

    static Runnable bind(JTable table, TableModel model, IntFunction<DashboardIssue> issueAt,
                     Predicate<DashboardIssue> matches, JTextField search) {
        var sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        Runnable apply = () -> sorter.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                var issue = issueAt.apply(entry.getIdentifier());
                return matches.test(issue)
                        && (issue.key() + " " + issue.summary()).toLowerCase(Locale.ROOT)
                                .contains(search.getText().strip().toLowerCase(Locale.ROOT));
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { apply.run(); }
            @Override public void removeUpdate(DocumentEvent event) { apply.run(); }
            @Override public void changedUpdate(DocumentEvent event) { apply.run(); }
        });
        return apply;
    }

}
