package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import org.junit.Test;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class DayEntriesPanelTest {
    @Test
    public void invokesActionsForDailyWorklogEntries() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocalDate monday = LocalDate.of(2026, 11, 30);
            var start = monday.atTime(9, 0).atZone(WorklogPeriod.ZONE).toOffsetDateTime();
            var first = new WorklogEntry("100", start, WorklogDuration.parse("30m"));
            var second = new WorklogEntry("200", start.plusHours(2), WorklogDuration.parse("1h"));
            var actions = new ArrayList<String>();
            var dayPanel = new DayEntriesPanel(
                    (day, entry) -> actions.add(entry == null ? "new:" + day.key() : "edit:" + entry.id()),
                    (_, entry) -> actions.add("delete:" + entry.id()), key -> actions.add("open:" + key));
            var selection = new DayEntriesPanel.Selection("DEMO-1", monday);
            dayPanel.display(selection, List.of(first, second), true);
            WorklogSwingTestSupport.buttons(dayPanel, "Edit").getLast().doClick(0);
            WorklogSwingTestSupport.buttons(dayPanel, "Delete").getFirst().doClick(0);
            WorklogSwingTestSupport.buttons(dayPanel, "New entry").getFirst().doClick(0);
            WorklogSwingTestSupport.buttons(dayPanel, "DEMO-1").getFirst().doClick(0);
            assertEquals(List.of("edit:200", "delete:100", "new:DEMO-1", "open:DEMO-1"), actions);
            dayPanel.display(selection, List.of(second), false);
            assertFalse(WorklogSwingTestSupport.buttons(dayPanel, "Delete").getFirst().isEnabled());
            var close = WorklogSwingTestSupport.buttons(dayPanel, "").stream()
                    .filter(button -> button.getIcon() == com.intellij.icons.AllIcons.Actions.Close)
                    .findFirst().orElseThrow();
            close.doClick(0);
            assertFalse(dayPanel.isVisible());
        });
    }
}
