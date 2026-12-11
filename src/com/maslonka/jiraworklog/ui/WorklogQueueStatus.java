package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogQueueStatus {
    private WorklogQueueStatus() {}

    static String saving(int count) {
        return text("saving.changes.to.jira") + " · " + text("worklog.queue.pending") + " " + count;
    }

    static void finish(TimesheetDisplay display, WorklogPeriod period, WorklogRefresh.Result result, boolean saved) {
        int lost = result.needsConnection() && saved ? display.pending.size() - 1 : 0;
        if (saved) display.pending.complete(result.report(), period, result.needsConnection());
        else if (result.report() != null) display.report(result.report(), period);
        if (result.needsConnection()) {
            display.connectionSetup(lost > 0 ? result.message() + " · " + text("worklog.queue.not.sent") + " " + lost : result.message());
        } else display.message(result.message());
    }
}
