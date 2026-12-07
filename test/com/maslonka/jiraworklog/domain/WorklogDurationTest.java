package com.maslonka.jiraworklog.domain;

import org.junit.Test;

public class WorklogDurationTest {
    @Test
    public void parsesPositiveDurations() {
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
    }

    @Test
    public void formatsExactAndDecimalHours() {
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
    }

    @Test
    public void roundsTimelineDurationsWithoutOverflow() {
        assert new WorklogDuration(3599).decimalHours().equals("1h");
        assert new WorklogDuration(3601).exact().equals("1h 1s");
    }
}
