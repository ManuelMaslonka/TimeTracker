package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import static com.maslonka.jiraworklog.ui.JiraIssuesFilter.*;
import static org.junit.Assert.*;

public class JiraIssueFiltersTest {
    @Test
    public void translatesIssueFiltersToJql() {
        assertTrue(ACTIVE.jql("").contains("assignee = currentUser() AND sprint in openSprints()"));
        assertTrue(FUTURE.jql("").contains("assignee = currentUser() AND sprint in futureSprints()"));
        assertTrue(WATCHED.jql("").startsWith("watcher = currentUser()"));
        assertTrue(PROJECT.jql(" demo ").startsWith("project = \"DEMO\""));
        assertTrue(PROJECT.jql("").startsWith("assignee = currentUser()"));
        assertThrows(IllegalArgumentException.class, () -> PROJECT.jql("DEMO OR project = OTHER"));
    }
}
