package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import org.junit.Test;
import javax.swing.*;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;

public class WorklogDayHeaderInputTest {
    @Test
    public void opensTheDateFromBothHeaders() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var date = LocalDate.of(2026, 12, 21);
            var period = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, date);
            var opened = new ArrayList<LocalDate>();
            var table = new WorklogTable(period, (row, column) -> {});
            WorklogDayHeaderInput.bindTable(table, opened::add);
            var header = table.getTableHeader();
            var dateColumn = header.getHeaderRect(2);
            click(header, dateColumn.x + dateColumn.width / 2);
            click(header, header.getHeaderRect(0).x + 5);
            var timeline = new WorklogTimeline(day -> {}, range -> {}, edit -> {}, issue -> {});
            timeline.onOpenDayOff(opened::add);
            timeline.showReport(period, new WorklogReport(List.of()));
            var days = (JPanel) timeline.getColumnHeader().getView();
            var day = (JPanel) days.getComponent(1);
            click(day.getComponent(0), 5);
            assertEquals(List.of(date, date.plusDays(1)), opened);
        });
    }

    private static void click(Component component, int x) {
        component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_CLICKED, 0,
                0, x, 5, 1, false, MouseEvent.BUTTON1));
    }
}
