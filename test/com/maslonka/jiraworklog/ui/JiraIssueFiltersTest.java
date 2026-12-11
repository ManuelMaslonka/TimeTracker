package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import static com.maslonka.jiraworklog.ui.JiraIssuesFilter.*;
import static org.junit.Assert.*;

public class JiraIssueFiltersTest {
    @Test
    public void translatesIssueFiltersToJql() {
        assertTrue(ACTIVE.jql("").contains("assignee = currentUser() AND sprint in openSprints() AND statusCategory != Done"));
        assertTrue(FUTURE.jql("").contains("assignee = currentUser() AND sprint in futureSprints() AND statusCategory != Done"));
        assertTrue(WATCHED.jql("").startsWith("watcher = currentUser()"));
        assertEquals("key = \"MFSRAPLPODRIS-553\"", PROJECT.jql(" mfsraplpodris-553 "));
        assertTrue(PROJECT.jql("").startsWith("updated >= -30d"));
        assertThrows(IllegalArgumentException.class, () -> PROJECT.jql("MFSRAPLPODRIS"));
        assertThrows(IllegalArgumentException.class, () -> PROJECT.jql("DEMO OR project = OTHER"));
    }
    @Test
    public void limitsBrowsingToMeWithoutRestrictingExactKeyLookup() {
        assertTrue(PROJECT.jql("", true).contains(" AND assignee = currentUser()"));
        assertEquals("key = \"DEMO-553\"", PROJECT.jql("DEMO-553", true));
        assertEquals("issuekey ~ \"-553\" ORDER BY key ASC", PROJECT.jql(" 553 ", true));
    }
}
