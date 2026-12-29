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
    public void keepsFirstDayVisibleAndRestoresTheIssueWhenWidened() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, LocalDate.of(2026, 12, 7));
            var table = new WorklogTable(period, (_, _) -> {});
            var viewport = new JViewport();
            viewport.setView(table);
            table.showPeriod(period);
            var columns = table.getColumnModel();
            int wide = columns.getColumn(0).getPreferredWidth();
            viewport.setSize(com.intellij.util.ui.JBUI.scale(390), 600);
            WorklogTableSetup.sizeColumns(table);
            assertTrue(columns.getColumn(0).getPreferredWidth() + columns.getColumn(1).getPreferredWidth() <= viewport.getWidth());
            for (int width : new int[]{1400, 1600}) {
                viewport.setSize(com.intellij.util.ui.JBUI.scale(width), 400);
                WorklogTableSetup.sizeColumns(table);
                assertEquals(wide, columns.getColumn(0).getPreferredWidth());
                int total = 0;
                for (int i = 0; i < columns.getColumnCount(); i++) total += columns.getColumn(i).getPreferredWidth();
                assertEquals(viewport.getWidth(), total);
            }
        });
    }

    @Test
    public void splitsALongSummaryIntoTwoLines() {
        var metrics = new JLabel().getFontMetrics(new java.awt.Font("Dialog", java.awt.Font.PLAIN, 12));
        String text = "Implement user authentication for every tenant";
        assertEquals(List.of(text), WrappedLabel.split(text, metrics, 5000));
        var lines = WrappedLabel.split(text, metrics, metrics.stringWidth("Implement user a"));
        assertEquals("Implement user", lines.getFirst());
        assertTrue(lines.size() == 2 && lines.getLast().endsWith("…"));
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
            assertEquals("1/1", ((JLabel) table.prepareRenderer(renderer, 0, ProgressTable.TOTAL)).getText());
            assertEquals("—", ((JLabel) table.prepareRenderer(renderer, 1, ProgressTable.TOTAL)).getText());
            var phase = (JLabel) table.prepareRenderer(renderer, 1, 1);
            assertEquals("analysis", phase.getText());
            assertEquals(ProgressTable.phaseColor("analysis"), phase.getForeground());
        });
    }

    @Test
    public void combinedFiltersKeepTheMatchingIssueKey() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var model = new JiraIssuesTableModel();
            var table = new JiraIssuesTable(model, JiraIssuesFilter.PROJECT);
            table.replace(List.of(new DashboardIssue("A-1", "First", "Task", "", "Open", null),
                    new DashboardIssue("B-2", "Second", "Task", "", "Open", null),
                    new DashboardIssue("B-3", "Third", "Task", "", "Closed", null)));
            table.search(issue -> issue.status().equals("Open"));
            table.projectFilter(issue -> issue.key().startsWith("B-"));
            assertEquals(1, table.getRowCount());
            assertEquals("B-2", model.issueAt(table.convertRowIndexToModel(0)).key());
        });
    }

    @Test
    public void monthAlignsSundayAndIncludesLastDay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var picked = new java.util.concurrent.atomic.AtomicReference<LocalDate>();
            var month = new MonthCalendar(picked::set);
            var period = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.of(2026, 3, 1));
            month.showReport(period, new com.maslonka.jiraworklog.domain.WorklogReport(List.of()));
            var days = (JPanel) month.getComponent(1);
            assertEquals(42, days.getComponentCount());
            ((JToggleButton) days.getComponent(6)).doClick(0);
            assertEquals(period.start(), picked.get());
            ((JToggleButton) days.getComponent(36)).doClick(0);
            assertEquals(period.end().minusDays(1), picked.get());
        });
    }
}
