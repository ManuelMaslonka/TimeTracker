package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.time.LocalDate;
import java.util.List;

public record WorklogReport(List<Issue> issues) {
    public WorklogReport {
        issues = List.copyOf(issues);
    }

    public WorklogDuration total(LocalDate day) {
        return new WorklogDuration(issues.stream().mapToLong(issue -> issue.total(day).seconds()).sum());
    }

    public static void validateIssueKey(String key) {
        if (!key.matches("[A-Z][A-Z0-9_]*-[1-9]\\d*")) {
            throw new IllegalArgumentException(text("enter.a.valid.jira.issue.key.e.g.task.123"));
        }
    }

    public record Issue(String key, String summary, String type, List<WorklogEntry> entries) {
        public Issue(String key, String summary, List<WorklogEntry> entries) { this(key, summary, "", entries); }

        public Issue {
            entries = List.copyOf(entries);
        }

        public WorklogDuration total(LocalDate day) {
            return new WorklogDuration(entries.stream()
                    .filter(entry -> day == null || day.equals(entry.day()))
                    .mapToLong(entry -> entry.duration().seconds()).sum());
        }
    }
}
