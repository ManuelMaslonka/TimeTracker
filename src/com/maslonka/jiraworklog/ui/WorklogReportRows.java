package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.time.LocalDate;
import java.util.List;

final class WorklogReportRows {
    private WorklogReportRows() {}

    static WorklogReport.Issue issueAt(WorklogReport report, int row) {
        return row < 0 || row >= report.issues().size() ? null : report.issues().get(row);
    }

    static String summaryForIssue(WorklogReport report, String key) {
        return report.issues().stream().filter(issue -> issue.key().equals(key))
                .map(WorklogReport.Issue::summary).findFirst().orElse("");
    }

    static List<WorklogEntry> entriesFor(WorklogReport report, String key, LocalDate day) {
        return report.issues().stream().filter(issue -> issue.key().equals(key))
                .flatMap(issue -> issue.entries().stream()).filter(entry -> entry.day().equals(day))
                .sorted(java.util.Comparator.comparing(entry -> entry.started().toInstant())).toList();
    }

}
