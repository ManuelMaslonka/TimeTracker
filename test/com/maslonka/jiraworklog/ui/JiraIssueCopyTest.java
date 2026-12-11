package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueComment;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class JiraIssueCopyTest {
    @Test
    public void includesTheKeySummaryDescriptionAndCommentsInOneCopy() {
        var issue = new IssueDetails("DEMO-1", "Example", "Description body", "Bug", "High",
                "Open", "new", "Sample User", "Major", "", "", "", "", "7.13",
                List.of(new IssueComment("Reviewer", "2026-12-07", "Comment body")), null, null,
                new com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueConnections(null, false, false, List.of(), List.of()), null, List.of(), null);
        String copied = IssueClipboardText.copyText(issue);
        assertTrue(copied.startsWith("DEMO-1 · Example\n"));
        assertTrue(copied.contains("Severity: Major"));
        assertTrue(copied.contains("Fix versions: 7.13"));
        assertTrue(copied.contains("Description body"));
        assertTrue(copied.contains("Reviewer · 2026-12-07\nComment body"));
    }
}
