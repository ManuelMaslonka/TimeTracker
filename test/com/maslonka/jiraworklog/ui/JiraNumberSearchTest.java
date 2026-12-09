package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssuePage;
import org.junit.Test;
import java.util.List;

import static org.junit.Assert.*;

public class JiraNumberSearchTest {
    @Test
    public void collectsExactNumbersFromEveryProjectPage() throws Exception {
        var first = new DashboardIssue("DEMO-553", "", "", "", "", null);
        var second = new DashboardIssue("OTHER-553", "", "", "", "", null);
        var longer = new DashboardIssue("DEMO-5530", "", "", "", "", null);
        var result = JiraNumberSearch.read("query", "553", (_, token) -> token == null
                ? new IssuePage(List.of(first, longer), "page2")
                : new IssuePage(List.of(first, second), null));
        assertEquals(List.of(first, second), result.issues());
        assertNull(result.nextToken());
    }
}
