package com.maslonka.jiraworklog.infrastructure;


import com.maslonka.jiraworklog.infrastructure.JiraIssueData;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

public class JiraDashboardPageTest {
    @Test
    public void readsDashboardFieldsAndPassesThePaginationToken() throws Exception {
        var requests = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("GET", method);
            assertNull(body);
            requests.add(path);
            if (requests.size() == 1) {
                return json("""
                        {"issues":[{"key":"DEMO-1","fields":{"summary":"Sample","issuetype":{"name":"Task"},
                        "priority":null,"status":{"name":"Open"},"timeestimate":0,"assignee":{"displayName":"Alex"}}}],
                        "nextPageToken":"a+b"}
                        """);
            }
            return json("""
                    {"issues":[{"key":"DEMO-2","fields":{"summary":"Other","timeestimate":null}}]}
                    """);
        });
        String jql = "watcher = currentUser()";
        var first = jira.dashboard().dashboardIssues(jql, null);
        assertEquals(new JiraIssueData.DashboardIssue("DEMO-1", "Sample", "Task", "", "Open", 0L, "Alex"), first.issues().getFirst());
        assertEquals("DEMO", first.issues().getFirst().projectKey());
        var second = jira.dashboard().dashboardIssues(jql, first.nextToken());
        assertNull(second.issues().getFirst().remainingSeconds());
        assertNull(second.nextToken());
        assertTrue(requests.getFirst().contains("jql=watcher+%3D+currentUser%28%29"));
        assertTrue(requests.getLast().endsWith("&nextPageToken=a%2Bb"));
    }
}
