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

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d.M.");
    transient WorklogPeriod period;

    boolean isDay(int column) { return column >= 2 && column < getColumnCount() - 1; }
    LocalDate day(int column) { return period.start().plusDays(column - 2L); }

    @Override public int getRowCount() { return report.issues().size(); }
    @Override public int getColumnCount() { return period.days() + 3; }

    @Override
    public String getColumnName(int column) {
        if (isDay(column)) {
            LocalDate date = day(column);
            return date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Texts.locale()) + " " + date.format(DATE);
        }
        return switch (column) {
            case 0 -> text("issue");
            case 1 -> text("summary");
            default -> text("total");
        };
    }

    @Override
    public String getValueAt(int index, int column) {
        if (column >= 2) {
            return durationAt(index, column).decimalHours();
        }
        var row = report.issues().get(index);
        return column == 0 ? row.key() : row.summary();
    }

    WorklogDuration durationAt(int index, int column) {
        LocalDate date = isDay(column) ? day(column) : null;
        return report.issues().get(index).total(date);
    }
}
