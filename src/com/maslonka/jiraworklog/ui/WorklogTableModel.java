package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTableModel extends AbstractTableModel {
    transient WorklogReport report = new WorklogReport(List.of());

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM", Texts.locale());
    transient WorklogPeriod period;

    boolean isDay(int column) { return column >= 1 && column < getColumnCount() - 1; }
    LocalDate day(int column) { return period.start().plusDays(column - 1L); }

    @Override public int getRowCount() { return report.issues().isEmpty() ? 0 : report.issues().size() + 1; }
    /** The last row adds up the days. */
    boolean isTotals(int row) { return row == report.issues().size(); }
    @Override public int getColumnCount() { return period.days() + 2; }

    @Override
    public String getColumnName(int column) {
        if (isDay(column)) {
            LocalDate date = day(column);
            return date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Texts.locale()) + " " + date.format(DATE);
        }
        return text(column == 0 ? "issue" : "total");
    }

    @Override
    public String getValueAt(int index, int column) {
        if (column == 0) return isTotals(index) ? text("daily.total") : report.issues().get(index).key();
        var duration = durationAt(index, column);
        return duration.seconds() == 0 ? "" : duration.exact();
    }

    WorklogDuration durationAt(int index, int column) {
        LocalDate date = isDay(column) ? day(column) : null;
        return isTotals(index) ? report.total(date) : report.issues().get(index).total(date);
    }
}
