package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.assertEquals;

public class IssueTimestampTest {
    @Test
    public void formatsJiraTimestampInThePluginLanguage() {
        String timestamp = "2026-05-05T15:02:51.302+0200";
        assertEquals("5. 5. 2026, 15:02", IssueTimestamp.format(timestamp, Locale.forLanguageTag("sk")));
        assertEquals("5. 5. 2026, 15:02", IssueTimestamp.format(timestamp, Locale.forLanguageTag("cs")));
        assertEquals("5/5/2026, 3:02 PM", IssueTimestamp.format(timestamp, Locale.ENGLISH));
    }

    @Test
    public void acceptsIsoOffsetsAndPreservesUnrecognizedTimestamps() {
        assertEquals("5/5/2026, 12:05 AM", IssueTimestamp.format("2026-05-05T00:05:00-04:00", Locale.US));
        assertEquals("unknown", IssueTimestamp.format("unknown", Locale.US));
    }
}
