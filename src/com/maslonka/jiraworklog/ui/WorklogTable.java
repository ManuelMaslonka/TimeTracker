package com.maslonka.jiraworklog.ui;

import com.intellij.ui.table.JBTable;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTable extends JBTable {
    private final WorklogTableModel worklogs = new WorklogTableModel();
    private final transient WorklogCellHover hover = new WorklogCellHover(this);

    WorklogTable(WorklogPeriod period, BiConsumer<Integer, Integer> openDay) {
        worklogs.period = period;
        setModel(worklogs);
        WorklogTableSetup.configure(this, worklogs, hover);
        WorklogTableInput.bind(this, hover, openDay);
    }

    void clearHover() { hover.clearHover(); }
    void showPeriod(WorklogPeriod period) {
        clearHover();
        worklogs.period = period;
        worklogs.report = new WorklogReport(List.of());
        worklogs.fireTableStructureChanged();
        getEmptyText().setText("");
        WorklogTableSetup.sizeColumns(this);
        getTableHeader().repaint();
    }

    void showReport(WorklogReport report) {
        clearHover();
        worklogs.report = report;
        worklogs.fireTableDataChanged();
        getEmptyText().setText(text("no.worklogs.in.this.period"));
        WorklogTableSetup.sizeIssueKey(this, report);
        getTableHeader().repaint();
    }

    WorklogReport report() { return worklogs.report; }
    WorklogReport.Issue issueAt(int row) { return WorklogReportRows.issueAt(worklogs.report, row); }
    WorklogReport.Issue issueForKey(String key) { return WorklogReportRows.issueForKey(worklogs.report, key); }
    String summaryForIssue(String key) { return WorklogReportRows.summaryForIssue(worklogs.report, key); }
    List<WorklogEntry> entriesFor(String key, LocalDate day) { return WorklogReportRows.entriesFor(worklogs.report, key, day); }
    boolean isDay(int column) { return worklogs.isDay(column); }
    LocalDate day(int column) { return worklogs.day(column); }
    boolean isWorklogCell(int row, int column) { return row >= 0 && row < worklogs.getRowCount() && isDay(column); }
}
