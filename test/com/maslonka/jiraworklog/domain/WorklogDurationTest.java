package com.maslonka.jiraworklog.domain;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertTrue;

public class WorklogDurationTest {
    @Test
    public void parsesPositiveDurations() {
        assertEquals(90 * 60L, WorklogDuration.parse("1H30M").seconds());
        assertEquals(90 * 60L, WorklogDuration.parse(" 1h 30m ").seconds());
        assertEquals(45 * 60L, WorklogDuration.parse("45m").seconds());
        assertEquals(120 * 60L, WorklogDuration.parse("2h").seconds());
        assertEquals(90 * 60L, WorklogDuration.parse("1h30m").seconds());
        assertEquals(60, WorklogDuration.parse("0h 1m").seconds());
        for (String invalid : java.util.List.of("0m", "-2h", "1h blah", "999999999h",
                "999999999999999999999m")) {
            try {
                WorklogDuration.parse(invalid);
                throw new AssertionError("Neplatné trvanie prešlo");
            } catch (IllegalArgumentException expected) {
                assertTrue(expected.getMessage().contains("positive duration"));
            }
        }
    }

    @Test
    public void formatsExactAndDecimalHours() {
        // Jira displays decimal hours, while the arithmetic uses unrounded worklog seconds.
        long friday = 1500 + 20099 + 2 * 3600 + 3600;
        long weekSeconds = (8 + 10) * 3600 + 8 * 3600 + 15 * 60 + 8 * 3600 + 45 * 60 + friday;
        assertEquals("0.42h", new WorklogDuration(1500).decimalHours());
        assertEquals("5.58h", new WorklogDuration(20099).decimalHours());
        assertEquals("9h", new WorklogDuration(friday).decimalHours());
        assertEquals("44h", new WorklogDuration(weekSeconds).decimalHours());
        assertEquals("43h 59m 59s", new WorklogDuration(weekSeconds).exact());
        assertTrue(new WorklogDuration(0).decimalHours().isEmpty());
        assertEquals("1h 1m 1s", new WorklogDuration(3661).exact());
    }

    @Test
    public void roundsTimelineDurationsWithoutOverflow() {
        assertEquals("1h", new WorklogDuration(3599).decimalHours());
        assertEquals("1h 1s", new WorklogDuration(3601).exact());
    }
}
