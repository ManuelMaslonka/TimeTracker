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
        if (saved) {
            var queue = display.pending;
            if (!result.written()) queue.problems.add(describe(queue.next()) + " · " + result.message());
            if (lost > 0) queue.writes().stream().skip(1).forEach(write ->
                    queue.problems.add(describe(write) + " · " + text("worklog.queue.not.sent")));
            queue.complete(result.report(), period, result.needsConnection());
        }
        else if (result.report() != null) display.report(result.report(), period);
        if (result.needsConnection()) {
            display.connectionSetup(lost > 0 ? result.message() + " · " + text("worklog.queue.not.sent") + " " + lost : result.message());
        } else display.message(result.message());
    }
    static String describe(TimesheetPendingPreview.Write write) {
        var change = write.change();
        var value = change.target();
        var start = value == null ? change.original().started() : value.start();
        var duration = value == null ? change.original().duration() : value.duration();
        var formatter = java.time.format.DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.SHORT)
                .withLocale(com.maslonka.jiraworklog.i18n.Texts.locale());
        return change.key() + " · " + formatter.format(start.atZoneSameInstant(WorklogPeriod.ZONE)) + " · " + duration.exact();
    }
}
