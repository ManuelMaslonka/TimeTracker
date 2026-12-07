package com.maslonka.jiraworklog.domain;

import org.junit.Test;

import java.time.LocalDate;

public class WorklogReportTest {
    @Test
    public void validatesIssueKeys() {
        WorklogReport.validateIssueKey("TEAM_1-42");
        boolean invalidIssueKey = false;
        try {
            WorklogReport.validateIssueKey("team-42");
        } catch (IllegalArgumentException _) {
            invalidIssueKey = true;
        }
        assert invalidIssueKey;
    }

    @Test
    public void totalsExactSecondsBeforeFormatting() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var start = java.time.OffsetDateTime.parse("2026-11-30T12:00:00+01:00");
        var report = new WorklogReport(java.util.List.of(
                new WorklogReport.Issue("DEMO-1", "First", java.util.List.of(
                        new WorklogEntry("1", start, new WorklogDuration(18)))),
                new WorklogReport.Issue("DEMO-2", "Second", java.util.List.of(
                        new WorklogEntry("2", start, new WorklogDuration(18)),
                        new WorklogEntry("3", start.plusDays(1), new WorklogDuration(60))))));
        assert report.total(monday).seconds() == 36;
        assert report.total(monday).decimalHours().equals("0.01h");
        assert report.total(null).seconds() == 96;
    }
}
