package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogColumn {
    private WorklogColumn() {}

    static WorklogTableHeader.Heading heading(WorklogTableModel worklogs, int column) {
        String title = worklogs.getColumnName(column);
        if (column < 2) {
            return new WorklogTableHeader.Heading(title, "", null, false, false, false);
        }
        LocalDate date = worklogs.isDay(column) ? worklogs.day(column) : null;
        var total = worklogs.report.total(date);
        String tooltip = total.seconds() == 0 ? null : text("total.label") + " " + total.exact();
        return new WorklogTableHeader.Heading(title, total.decimalHours(), tooltip,
                isToday(worklogs, column), isWeekend(worklogs, column), isTotal(worklogs, column));
    }

    static boolean isTotal(WorklogTableModel worklogs, int column) { return column == worklogs.getColumnCount() - 1; }

    static boolean isToday(WorklogTableModel worklogs, int column) {
        return worklogs.isDay(column) && worklogs.day(column).equals(LocalDate.now(WorklogPeriod.ZONE));
    }

    static boolean isWeekend(WorklogTableModel worklogs, int column) {
        return worklogs.isDay(column) && worklogs.day(column).getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue();
    }

}
