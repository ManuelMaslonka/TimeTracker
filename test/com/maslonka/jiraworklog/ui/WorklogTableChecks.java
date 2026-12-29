package com.maslonka.jiraworklog.ui;


import java.awt.event.MouseEvent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

final class WorklogTableChecks {
    private WorklogTableChecks() {}

    static void verifyTableDayDetails(WorklogPanel panel, WorklogTable table, DayEntriesPanel details) {
        panel.openDay(1, 1);
        assertFalse(details.isVisible());
        table.changeSelection(0, 1, false, false);
        var cell = table.getCellRect(0, 1, false);
        var click = new MouseEvent(table, MouseEvent.MOUSE_CLICKED, 1, 0,
                cell.x + 2, cell.y + 2, 1, false, MouseEvent.BUTTON1);
        table.dispatchEvent(click);
        assertTrue(details.isVisible());
        assertEquals("DEMO-1", details.selection().key());
        assertEquals(2, WorklogSwingTestSupport.buttons(details, "Edit").size());
        assertEquals(2, WorklogSwingTestSupport.buttons(details, "Delete").size());
        assertEquals(1, WorklogSwingTestSupport.buttons(details, "Log work").size());
        table.getActionMap().get("ris.tasks.openDay").actionPerformed(null);
        assertFalse(details.isVisible());
    }

    static void verifyDisplayedTotals(WorklogTable table) {
        assertTrue(table.getColumnName(1).startsWith("Mon "));
        assertEquals("1h 30m", table.getValueAt(0, 1));
        assertEquals("", table.getValueAt(0, 2));
        assertEquals(2, table.getRowCount());
        assertEquals("DEMO-1", table.issueAt(0).key());
        assertNull(table.issueAt(1));
        assertEquals("1h 30m", WorklogSwingTestSupport.renderedCell(table, 1, 1).getText());
        assertEquals("0h", WorklogSwingTestSupport.renderedCell(table, 1, 2).getText());
        assertEquals("1h 30m", WorklogSwingTestSupport.renderedCell(table, 1, table.getColumnCount() - 1).getText());
        assertNotNull(table.prepareRenderer(table.getCellRenderer(0, 0), 0, 0));
    }
}
