package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimelineTileTest {
    @Test
    public void tileColorsFollowThemeWithoutRecreatingTheTile() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            boolean dark = !JBColor.isBright();
            try {
                var tone = TimelineIssueTone.forType("Task");
                JBColor.setDark(false);
                int light = tone.fill().getRGB();
                assertNotEquals(light, tone.edge().getRGB());
                JBColor.setDark(true);
                assertNotEquals(light, tone.fill().getRGB());
                assertNotEquals(tone.fill().getRGB(), tone.edge().getRGB());
            } finally {
                JBColor.setDark(dark);
            }
        });
    }

    @Test
    public void shortBugOpensWorkLogAndShowsIssueLinkOnlyWhenItFits() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var date = LocalDate.of(2026, 12, 7);
            var entry = new WorklogEntry("100", date.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime(),
                    WorklogDuration.parse("5m"));
            var issue = new WorklogReport.Issue("DEMO-1", "Short bug", "Bug", List.of(entry));
            var opened = new ArrayList<WorklogReport.Issue>();
            var logs = new ArrayList<DayEntriesPanel.Selection>();
            var canvas = new TimelineCanvas(logs::add, _ -> {}, _ -> {}, opened::add);
            var report = new WorklogReport(List.of(issue));
            canvas.show(WorklogPeriod.current(WorklogPeriod.Mode.WEEK, date), report);
            canvas.days.setSize(canvas.days.getPreferredSize());
            canvas.days.doLayout();
            var monday = (JPanel) canvas.days.getComponent(0);
            monday.doLayout();
            var button = (JButton) monday.getComponent(0);
            var link = (JButton) button.getComponent(0);
            assertFalse(link.isVisible());
            assertTrue(button.getComponent(1).isVisible());
            assertFalse(button.getComponent(2).isVisible());
            assertFalse(button.getComponent(3).isVisible());
            assertEquals(TimelineIssueTone.forType("Bug").fill(), button.getBackground());
            assertNotEquals(TimelineIssueTone.forType("Task").fill(), button.getBackground());
            assertTrue(button.getToolTipText().contains("Short bug"));
            button.doClick(0);
            assertEquals(List.of(new DayEntriesPanel.Selection(issue.key(), date)), logs);
            assertTrue(opened.isEmpty());

            var blocks = TimelineLayout.blocks(report, date);
            TimelineTileBounds.layout(monday, blocks, 600);
            assertEquals("DEMO-1", link.getText());
            assertTrue(link.isVisible());
            assertTrue(button.getComponent(2).isVisible());
            assertTrue(button.getComponent(3).isVisible());
            assertEquals("Short bug", ((javax.swing.JLabel) button.getComponent(2)).getText());
            assertEquals("09:00 – 09:05", ((javax.swing.JLabel) button.getComponent(3)).getText());
            link.doClick(0);
            assertEquals(List.of(issue), opened);
            monday.setSize(40, monday.getHeight());
            TimelineTileBounds.layout(monday, blocks, 600);
            assertTrue(link.isVisible());
            assertEquals("↗", link.getText());
            assertFalse(button.getComponent(3).isVisible());
        });
    }
}
