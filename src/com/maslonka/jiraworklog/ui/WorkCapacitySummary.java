package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import java.text.MessageFormat;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorkCapacitySummary {
    final JBLabel label = new JBLabel();
    private WorklogPeriod period;
    private WorklogReport report;
    private boolean pending;

    WorkCapacitySummary() { clear(); }

    void clear() {
        report = null;
        label.setVisible(false);
    }

    void show(WorklogPeriod period, WorklogReport report, boolean pending) {
        this.period = period;
        this.report = report;
        this.pending = pending;
        refresh();
    }

    void refresh() {
        if (report == null) return;
        var balance = TimesheetTotals.forPeriod(period, report);
        long difference = balance.difference();
        String key = difference < 0 ? "capacity.over" : "capacity.remaining";
        String totalKey = pending ? "capacity.projected" : balance.credited() > 0 ? "capacity.accounted" : "capacity.logged";
        String total = MessageFormat.format(text(totalKey), TimesheetTotals.duration(balance.accounted()),
                TimesheetTotals.duration(balance.target()));
        String status = TimesheetHolidays.status(period);
        label.setText(total + "  ·  " + MessageFormat.format(text(key), TimesheetTotals.duration(Math.abs(difference)))
                + (status.isEmpty() ? "" : "  ·  " + status));
        String breakdown = TimesheetTotals.breakdown(balance);
        label.setToolTipText(breakdown.isEmpty() ? null : breakdown);
        label.setVisible(true);
    }

}
