package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JComboBox;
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
            var views = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            var scrollPane = (JScrollPane) views.getComponent(0);
            var table = (WorklogTable) scrollPane.getViewport().getView();
            var timeline = (WorklogTimeline) views.getComponent(1);
            var toolbar = (JPanel) layout.getLayoutComponent(BorderLayout.NORTH);
            var ranges = (JPanel) toolbar.getComponent(0);
            var view = (JComboBox<?>) ranges.getComponent(0);
            var details = (DayEntriesPanel) layout.getLayoutComponent(BorderLayout.EAST);
            LocalDate monday = WorklogPeriod.current(WorklogPeriod.Mode.WEEK,
                    LocalDate.now(WorklogPeriod.ZONE)).start();
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var second = new WorklogEntry("200", start.plusHours(2), WorklogDuration.parse("1h"));
            panel.showReport(new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(first, second)))));

            WorklogTableChecks.verifyDisplayedTotals(table);
            WorklogTableChecks.verifyTableDayDetails(panel, table, details);

            assertTrue(!timeline.isVisible() && scrollPane.isVisible());
            view.setSelectedIndex(1);
            assertTrue(timeline.isVisible() && !scrollPane.isVisible());
            assertEquals(7, ((JPanel) timeline.getColumnHeader().getView()).getComponentCount());
            WorklogSwingTestSupport.buttons(timeline, "DEMO-1 · 30m").getFirst().doClick(0);
            assertTrue(details.isVisible() && details.selection().day().equals(monday));
            assertEquals(2, WorklogSwingTestSupport.buttons(details, "Edit").size());
            view.setSelectedIndex(0);
            assertTrue(scrollPane.isVisible() && !timeline.isVisible());
            assertEquals("1.5h", table.getValueAt(0, 2));

            panel.showReport(new WorklogReport(List.of()));
            assertEquals(0, table.getRowCount());
            assertTrue(WorklogSwingTestSupport.headerSum(table, 2).isEmpty());
            assertTrue(WorklogSwingTestSupport.headerSum(table, table.getColumnCount() - 1).isEmpty());
        });
    }
}
