package com.maslonka.jiraworklog.ui;

import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTable extends JBTable {
    private WorklogReport fullReport = new WorklogReport(List.of());
    private final WorklogTableModel worklogs = new WorklogTableModel();
    private final transient WorklogCellHover hover = new WorklogCellHover(this);

    WorklogTable(WorklogPeriod period, BiConsumer<Integer, Integer> openDay) {
        worklogs.period = period;
        setModel(worklogs);
        WorklogTableSetup.configure(this, worklogs, hover);
        WorklogTableInput.bind(this, hover, openDay);
    }

    @Override public java.awt.Dimension getPreferredScrollableViewportSize() {
        var size = getPreferredSize();
        return new java.awt.Dimension(size.width, Math.max(size.height, JBUI.scale(150)));
    }
    void clearHover() { hover.clearHover(); }
    void showPeriod(WorklogPeriod period) {
        clearHover();
        worklogs.period = period;
        fullReport = new WorklogReport(List.of());
        worklogs.report = fullReport;
        worklogs.fireTableStructureChanged();
        getEmptyText().setText("");
        WorklogTableSetup.sizeColumns(this);
        getTableHeader().repaint();
    }

    void setFullReport(WorklogReport report) { fullReport = report; }

    void showReport(WorklogReport report) {
        setFullReport(report);
        showFiltered(report);
    }

    void showFiltered(WorklogReport report) {
        clearHover();
        worklogs.report = report;
        worklogs.fireTableDataChanged();
        getEmptyText().setText(text("no.worklogs.in.this.period"));
        if (!report.issues().isEmpty()) setRowHeight(report.issues().size(), JBUI.scale(55));
        getTableHeader().repaint();
    }

    WorklogReport report() { return fullReport; }
    WorklogReport.Issue issueAt(int row) { return WorklogReportRows.issueAt(worklogs.report, row); }
    WorklogReport.Issue issueForKey(String key) { return WorklogReportRows.issueForKey(fullReport, key); }
    String summaryForIssue(String key) { return WorklogReportRows.summaryForIssue(fullReport, key); }
    List<WorklogEntry> entriesFor(String key, LocalDate day) { return WorklogReportRows.entriesFor(fullReport, key, day); }
    boolean isDay(int column) { return worklogs.isDay(column); }
    LocalDate day(int column) { return worklogs.day(column); }
    boolean isWorklogCell(int row, int column) { return row >= 0 && row < worklogs.report.issues().size() && isDay(column); }
}
