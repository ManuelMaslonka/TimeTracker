package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.TaskState;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;
import org.junit.Test;

import javax.swing.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class WorklogLayoutTest {
    @Test
    public void keepsFirstDayVisibleAndRestoresSummaryWhenWidened() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, LocalDate.of(2026, 12, 7));
            var table = new WorklogTable(period, (_, _) -> {});
            var viewport = new JViewport();
            viewport.setView(table);
            table.showPeriod(period);
            var columns = table.getColumnModel();
            int wide = columns.getColumn(1).getPreferredWidth();
            viewport.setSize(com.intellij.util.ui.JBUI.scale(390), 600);
            WorklogTableSetup.sizeSummary(table);
            assertTrue(columns.getColumn(0).getPreferredWidth() + columns.getColumn(1).getPreferredWidth()
                    + columns.getColumn(2).getPreferredWidth() <= viewport.getWidth());
            viewport.setSize(1400, 400);
            WorklogTableSetup.sizeSummary(table);
            assertEquals(wide, columns.getColumn(1).getPreferredWidth());
        });
    }

    @Test
    public void opensSelectedIssueOnEnterAndKeepsLoadingEmptyAndErrorDistinct() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var table = new JiraIssuesTable(new JiraIssuesTableModel(), JiraIssuesFilter.ACTIVE);
            table.replace(List.of(new DashboardIssue("APP-1", "Session", "Task", "", "Open", null)));
            var opened = new java.util.ArrayList<Integer>();
            table.onOpen(() -> opened.add(table.getSelectedRow()));
            table.setRowSelectionInterval(0, 0);
            table.getActionMap().get(table.getInputMap().get(KeyStroke.getKeyStroke("ENTER"))).actionPerformed(null);
            assertEquals(List.of(0), opened);

            var footer = new JiraIssuesFooter(() -> {});
            var status = (JLabel) footer.getComponent(0);
            footer.loading();
            var loading = status.getText();
            footer.page(true, false);
            assertNotEquals(loading, status.getText());
            assertTrue(status.isVisible());
            footer.message("Offline");
            assertEquals("Offline", status.getText());
        });
    }

    @Test
    public void progressRendererClearsCompletionBetweenRowsAndColumns() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var model = new ProgressTableModel();
            var table = new ProgressTable(model);
            model.setRows(List.of(
                    new LocalTaskFolder.Row(new TaskState("APP-1", "done", "",
                            List.of(new TaskState.Step(1, "Review", "done"))), Path.of("a")),
                    new LocalTaskFolder.Row(new TaskState("APP-2", "analysis", "", List.of()), Path.of("b"))));
            var renderer = table.getCellRenderer(0, 2);
            assertEquals("✓ 1/1", ((JLabel) table.prepareRenderer(renderer, 0, 2)).getText());
            assertEquals("—", ((JLabel) table.prepareRenderer(renderer, 1, 2)).getText());
            var phase = (JLabel) table.prepareRenderer(renderer, 1, 1);
            assertEquals("analysis", phase.getText());
            assertEquals(table.getForeground(), phase.getForeground());
        });
    }
}
