package com.maslonka.jiraworklog.ui;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WorklogTimelineDragTest {
    @Test
    public void dragsAndResizesExistingBlock() throws Exception {
        var edits = new ArrayList<TimelineLayout.Edit>();
        var clicked = new ArrayList<WorklogReport.Issue>();
        LocalDate day = LocalDate.of(2026, 11, 30);
        SwingUtilities.invokeAndWait(() -> {
            var timeline = new WorklogTimeline(_ -> {}, _ -> {}, edits::add, clicked::add);
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, day);
            var entry = new WorklogEntry("100", day.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime(),
                    WorklogDuration.parse("30m"));
            timeline.showReport(period, new WorklogReport(List.of(new WorklogReport.Issue("DEMO-1", "Demo", List.of(entry)))));
            var columns = (JPanel) timeline.getViewport().getView();
            columns.setSize(columns.getPreferredSize());
            columns.doLayout();
            var monday = (JPanel) columns.getComponent(0);
            monday.doLayout();
            var button = (JButton) monday.getComponent(0);
            int hour = columns.getHeight() / 24;
            WorklogSwingTestSupport.drag(button, 8, monday.getWidth() + 8, 8 + hour / 4);
            WorklogSwingTestSupport.drag(button, button.getHeight() - 3, 8, button.getHeight() - 3 + hour / 2);
        });
        SwingUtilities.invokeAndWait(() -> {
            assertTrue(clicked.isEmpty());
            assertEquals(2, edits.size());
            var move = edits.getFirst();
            assertFalse(move.resize());
            assertEquals(day.plusDays(1), move.interval().start().toLocalDate());
            assertEquals(java.time.LocalTime.of(9, 15), move.interval().start().toLocalTime());
            assertEquals(1800, move.interval().duration().seconds());
            var resize = edits.getLast();
            assertTrue(resize.resize());
            assertEquals(3600, resize.interval().duration().seconds());
        });
    }
}
