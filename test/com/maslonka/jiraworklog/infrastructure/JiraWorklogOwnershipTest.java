package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData;
import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class JiraWorklogOwnershipTest {
    @Test
    public void changesOnlyWorklogsOwnedByTheCurrentAccount() throws Exception {
        var requests = new java.util.ArrayList<String>();
        var jira = new JiraWorklogs((method, path, _) -> {
            requests.add(method + " " + path);
            return "GET".equals(method) ? JsonParser.parseString("{\"accountId\":\"me\"}") : null;
        });
        var started = java.time.OffsetDateTime.parse("2026-12-07T10:00:00+01:00");
        var own = new JiraIssueData.IssueWorklog("1", "Sam", "me", started, 3600, true);
        var other = new JiraIssueData.IssueWorklog("2", "Sam", "someone-else", started, 3600, true);
        var interval = new com.maslonka.jiraworklog.domain.WorklogInterval(started,
                new com.maslonka.jiraworklog.domain.WorklogDuration(1800));
        jira.issueTimes().editOwnWorklog("DEMO-1", own, interval);
        jira.issueTimes().deleteOwnWorklog("DEMO-1", own);
        org.junit.Assert.assertThrows(java.io.IOException.class, () -> jira.issueTimes().deleteOwnWorklog("DEMO-1", other));
        assertEquals(java.util.List.of("GET /myself", "PUT /issue/DEMO-1/worklog/1?adjustEstimate=leave",
                "GET /myself", "DELETE /issue/DEMO-1/worklog/1?adjustEstimate=leave", "GET /myself"), requests);
    }
}
