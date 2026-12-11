package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

record PendingWorklog(String key, WorklogEntry original, WorklogInterval target, WorklogChange write) {
    static final String MARKER = "pending";

    boolean affects(String issueKey, LocalDate day) {
        return key.equals(issueKey) && (day.equals(marker().day()) || original != null && day.equals(original.day()));
    }

    WorklogReport preview(WorklogReport report, WorklogPeriod period) {
        var entry = marker();
        var rows = new ArrayList<WorklogReport.Issue>();
        boolean visible = !entry.day().isBefore(period.start()) && entry.day().isBefore(period.end());
        for (var issue : report.issues()) {
            if (!key.equals(issue.key())) {
                rows.add(issue);
                continue;
            }
            var entries = new ArrayList<>(issue.entries());
            if (original != null) entries.removeIf(log -> log.id().equals(original.id()));
            if (visible) entries.add(entry);
            rows.add(new WorklogReport.Issue(key, issue.summary(), issue.type(), entries));
        }
        if (visible && rows.stream().noneMatch(issue -> key.equals(issue.key()))) {
            rows.add(new WorklogReport.Issue(key, "", List.of(entry)));
        }
        return new WorklogReport(rows);
    }

    private WorklogEntry marker() {
        return target == null ? new WorklogEntry(MARKER, original.started(), original.duration())
                : new WorklogEntry(MARKER, target.start(), target.duration());
    }
}
