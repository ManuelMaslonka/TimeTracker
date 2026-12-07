package com.maslonka.jiraworklog.ui;


import java.awt.event.MouseEvent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

final class WorklogTableChecks {
    private WorklogTableChecks() {}

    static void verifyTableDayDetails(WorklogPanel panel, WorklogTable table, DayEntriesPanel details) {
        panel.openDay(1, 2);
        assertFalse(details.isVisible());
        table.changeSelection(0, 2, false, false);
        var cell = table.getCellRect(0, 2, false);
        var click = new MouseEvent(table, MouseEvent.MOUSE_CLICKED, 1, 0,
                cell.x + 2, cell.y + 2, 1, false, MouseEvent.BUTTON1);
        table.dispatchEvent(click);
        assertTrue(details.isVisible());
        assertEquals("DEMO-1", details.selection().key());
        assertEquals(2, WorklogSwingTestSupport.buttons(details, "Edit").size());
        assertEquals(2, WorklogSwingTestSupport.buttons(details, "Delete").size());
        assertEquals(1, WorklogSwingTestSupport.buttons(details, "New entry").size());
        table.getActionMap().get("ris.tasks.openDay").actionPerformed(null);
        assertFalse(details.isVisible());
    }

    static void verifyDisplayedTotals(WorklogTable table) {
        assertTrue(table.getColumnName(2).startsWith("Mon "));
        assertEquals("1.5h", table.getValueAt(0, 2));
        assertEquals("", table.getValueAt(0, 3));
        assertEquals(1, table.getRowCount());
        assertEquals("1.5h", WorklogSwingTestSupport.headerSum(table, 2));
        assertTrue(WorklogSwingTestSupport.headerSum(table, 3).isEmpty());
        assertEquals("1.5h", WorklogSwingTestSupport.headerSum(table, table.getColumnCount() - 1));
        assertNotNull(table.prepareRenderer(table.getCellRenderer(0, 3), 0, 3));
    }
}
