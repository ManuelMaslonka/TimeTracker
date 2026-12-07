package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class IssueShortcutEntriesTest {
    @Test
    public void pinsDeduplicatesAndCapsRecentEntries() {
        var pinned = new IssueMatch("DEMO-1", "Standup");
        var entries = new IssueShortcutEntries(List.of(), List.of()).toggle(pinned);
        assertTrue(entries.isPinned(pinned.key()));
        for (int i = 2; i < 13; i++) entries = entries.remember(new IssueMatch("DEMO-" + i, "Example"));
        assertEquals(10, entries.recent().size());
        entries = entries.remember(new IssueMatch(pinned.key(), ""));
        assertEquals(pinned, entries.recent().getFirst());
        entries = entries.remember(pinned).toggle(pinned);
        assertFalse(entries.isPinned(pinned.key()));
        assertEquals(1, entries.recent().stream().filter(match -> match.key().equals(pinned.key())).count());
    }
}
