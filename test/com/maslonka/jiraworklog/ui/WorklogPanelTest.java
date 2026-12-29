package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JToggleButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorklogPanelTest {
    @Test
    public void rendersWorklogTableAndTimeline() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new WorklogPanel(null, () -> {});
            var layout = (BorderLayout) panel.getLayout();
            var main = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            var views = (JPanel) ((BorderLayout) main.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            var tableCard = (NotedView) views.getComponent(0);
            var timelineCard = (NotedView) views.getComponent(1);
            var scrollPane = (JScrollPane) tableCard.view();
            var table = (WorklogTable) scrollPane.getViewport().getView();
            var timeline = (WorklogTimeline) timelineCard.view();
            var toolbar = (JPanel) layout.getLayoutComponent(BorderLayout.NORTH);
            var commands = (JPanel) toolbar.getComponent(0);
            var viewsToggle = (JPanel) commands.getComponent(0);
            var details = (DayEntriesPanel) layout.getLayoutComponent(BorderLayout.EAST);
            LocalDate monday = WorklogPeriod.current(WorklogPeriod.Mode.WEEK,
                    LocalDate.now(WorklogPeriod.ZONE)).start();
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var second = new WorklogEntry("200", start.plusHours(2), WorklogDuration.parse("1h"));
            panel.showReport(new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(first, second)))));

            WorklogTableChecks.verifyDisplayedTotals(table);
            WorklogTableChecks.verifyTableDayDetails(panel, table, details);

            assertTrue(!timelineCard.isVisible() && tableCard.isVisible());
            ((JToggleButton) viewsToggle.getComponent(2)).doClick(0);
            assertTrue(timelineCard.isVisible() && !tableCard.isVisible());
            assertEquals(7, ((JPanel) timeline.getColumnHeader().getView()).getComponentCount());
            ((JToggleButton) viewsToggle.getComponent(0)).doClick(0);
            assertTrue(tableCard.isVisible() && !timelineCard.isVisible());
            assertEquals("1h 30m", table.getValueAt(0, 1));

            panel.showReport(new WorklogReport(List.of()));
            assertEquals(0, table.getRowCount());
        });
    }
}
