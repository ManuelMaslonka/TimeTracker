package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;

import javax.swing.Timer;
import javax.swing.SwingUtilities;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class WorklogTableHoverTest {
    @Test
    public void showsAddIconAfterHoverDelay() throws Exception {
        var callbacks = new ArrayList<String>();
        WorklogTable[] holder = new WorklogTable[1];
        var check = new FutureTask<Void>(() -> {
            var table = holder[0];
            assertSame(com.intellij.icons.AllIcons.General.InlineAdd, WorklogSwingTestSupport.renderedCell(table, 0, 3).getIcon());
            assertNull(WorklogSwingTestSupport.renderedCell(table, 0, 4).getIcon());
            assertNull(WorklogSwingTestSupport.renderedCell(table, 1, 3).getIcon());
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_EXITED, 1, 0, -1, -1, 0, false));
            assertNull(WorklogSwingTestSupport.renderedCell(table, 0, 3).getIcon());
            table.changeSelection(0, 3, false, false);
            table.getActionMap().get("ris.tasks.openDay").actionPerformed(null);
            assertEquals(List.of("0:3"), callbacks);
            return null;
        });
        SwingUtilities.invokeAndWait(() -> {
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, LocalDate.of(2026, 11, 30));
            var table = new WorklogTable(period, (row, column) -> callbacks.add(row + ":" + column));
            holder[0] = table;
            table.showPeriod(period);
            var entry = new WorklogEntry("100", period.start().atTime(9, 0)
                    .atZone(WorklogPeriod.ZONE).toOffsetDateTime(), WorklogDuration.parse("30m"));
            table.showReport(new WorklogReport(List.of(
                    new WorklogReport.Issue("DEMO-1", "Demo", List.of(entry)),
                    new WorklogReport.Issue("DEMO-2", "Druhý ticket", List.of(entry)))));
            var cell = table.getCellRect(0, 3, false);
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_MOVED, 1, 0,
                    cell.x + 2, cell.y + 2, 0, false));
            assertNull(WorklogSwingTestSupport.renderedCell(table, 0, 3).getIcon());
            Timer verify = new Timer(700, _ -> check.run());
            verify.setRepeats(false);
            verify.start();
        });
        check.get(5, TimeUnit.SECONDS);
    }
}
