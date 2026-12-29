package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorklogIssueNavigationTest {
    @Test
    public void returnsToTheSameIssueAfterRowsMove() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var first = new WorklogReport.Issue("DEMO-1", "First", List.of());
            var target = new WorklogReport.Issue("DEMO-2", "Target", List.of());
            panel.showReport(new WorklogReport(List.of(first, target)));
            var returnToIssue = panel.returnToIssue(target.key());
            panel.showReport(new WorklogReport(List.of(target, first)));
            returnToIssue.run();
            var main = (JPanel) ((BorderLayout) panel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            var cards = (JPanel) ((BorderLayout) main.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            var scroll = (JScrollPane) ((NotedView) cards.getComponent(0)).view();
            var table = (WorklogTable) scroll.getViewport().getView();
            assertEquals(0, table.getSelectedRow());
            assertEquals(0, table.getSelectedColumn());
            assertEquals(target.key(), java.util.Objects.requireNonNull(table.issueAt(table.getSelectedRow())).key());
        });
    }

    @Test
    public void opensIssueDetailFromTheKeyColumn() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var issue = new WorklogReport.Issue("DEMO-1", "Example", List.of());
            panel.showReport(new WorklogReport(List.of(issue)));
            var opened = new java.util.ArrayList<WorklogReport.Issue>();
            panel.onOpenIssue(opened::add);
            panel.openDay(0, 8);
            panel.openDay(-1, 0);
            assertTrue(opened.isEmpty());
            panel.openDay(0, 0);
            assertEquals(List.of(issue), opened);
        });
    }
}
