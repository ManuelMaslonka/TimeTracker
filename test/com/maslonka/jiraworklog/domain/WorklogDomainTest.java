package com.maslonka.jiraworklog.domain;

import org.junit.Test;

import java.time.LocalDate;

public class WorklogDomainTest {
    @Test
    public void verifiesWorklogDomainRules() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        assert WorklogDuration.parse("1H30M").seconds() == 90 * 60L;
        assert WorklogDuration.parse(" 1h 30m ").seconds() == 90 * 60L;
        assert WorklogDuration.parse("45m").seconds() == 45 * 60L;
        assert WorklogDuration.parse("2h").seconds() == 120 * 60L;
        assert WorklogDuration.parse("1h30m").seconds() == 90 * 60L;
        assert WorklogDuration.parse("0h 1m").seconds() == 60;
        for (String invalid : java.util.List.of("0m", "-2h", "1h blah", "999999999h",
                "999999999999999999999m")) {
            try {
                WorklogDuration.parse(invalid);
                throw new AssertionError("Neplatné trvanie prešlo");
            } catch (IllegalArgumentException expected) {
                assert expected.getMessage().contains("positive duration");
            }
        }
        WorklogReport.validateIssueKey("TEAM_1-42");
        boolean invalidIssueKey = false;
        try {
            WorklogReport.validateIssueKey("team-42");
        } catch (IllegalArgumentException _) {
            invalidIssueKey = true;
        }
        assert invalidIssueKey;
        boolean zeroDuration = false;
        try {
            new WorklogInterval(java.time.OffsetDateTime.parse("2026-11-30T12:00:00+01:00"),
                    new WorklogDuration(0));
        } catch (IllegalArgumentException _) {
            zeroDuration = true;
        }
        assert zeroDuration;
        // Jira displays decimal hours, while the arithmetic uses unrounded worklog seconds.
        long friday = 1500 + 20099 + 2 * 3600 + 3600;
        long weekSeconds = (8 + 10) * 3600 + 8 * 3600 + 15 * 60 + 8 * 3600 + 45 * 60 + friday;
        assert new WorklogDuration(1500).decimalHours().equals("0.42h");
        assert new WorklogDuration(20099).decimalHours().equals("5.58h");
        assert new WorklogDuration(friday).decimalHours().equals("9h");
        assert new WorklogDuration(weekSeconds).decimalHours().equals("44h");
        assert new WorklogDuration(weekSeconds).exact().equals("43h 59m 59s");
        assert new WorklogDuration(0).decimalHours().isEmpty();
        assert new WorklogDuration(3661).exact().equals("1h 1m 1s");
        var week = WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday.plusDays(3));
        assert week.start().equals(monday) && week.days() == 7;
        var tuesday = new WorklogPeriod(monday.plusDays(1), 0, WorklogPeriod.Mode.WEEK);
        assert tuesday.days() == 7 && tuesday.end().minusDays(1).equals(monday.plusDays(7));
        assert tuesday.move(1).start().equals(tuesday.end());
        var february = WorklogPeriod.current(WorklogPeriod.Mode.MONTH, LocalDate.of(2028, 2, 20));
        assert february.start().equals(LocalDate.of(2028, 2, 1)) && february.days() == 29;
        var customMonth = new WorklogPeriod(LocalDate.of(2026, 1, 31), 0, WorklogPeriod.Mode.MONTH);
        assert customMonth.end().equals(LocalDate.of(2026, 2, 28));
        assert customMonth.move(1).start().equals(customMonth.end());
        assert customMonth.move(1).end().equals(LocalDate.of(2026, 3, 31));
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
        var beforeMidnight = WorklogInterval.resolve(monday.atTime(23, 45), null);
        var overnight = WorklogInterval.until(beforeMidnight, java.time.LocalTime.of(0, 30));
        assert overnight.duration().seconds() == 2700;
        var springDay = LocalDate.of(2026, 3, 29);
        var beforeJump = WorklogInterval.resolve(springDay.atTime(1, 30), null);
        assert WorklogInterval.until(beforeJump, java.time.LocalTime.of(3, 30)).duration().seconds() == 3600;
        var overlapDay = LocalDate.of(2026, 10, 25);
        var earlierOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+02:00");
        assert WorklogInterval.resolve(overlapDay.atTime(2, 30), earlierOffset).equals(earlierOffset);
        var laterOffset = java.time.OffsetDateTime.parse("2026-10-25T02:30:00+01:00");
        assert WorklogInterval.resolve(overlapDay.atTime(2, 30), laterOffset).equals(laterOffset);
        boolean nonPositiveInterval = false;
        try {
            WorklogInterval.until(beforeMidnight, monday.atTime(23, 45));
        } catch (IllegalArgumentException _) {
            nonPositiveInterval = true;
        }
        assert nonPositiveInterval;
        try {
            WorklogInterval.resolve(springDay.atTime(2, 15), null);
            throw new AssertionError("Miestny čas počas preskočenej hodiny prešiel");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("clock change");
        }
    }

    @Test
    public void roundsTimelineDurationsWithoutOverflow() {
        assert new WorklogDuration(3599).decimalHours().equals("1h");
        assert new WorklogDuration(3601).exact().equals("1h 1s");
    }
}
