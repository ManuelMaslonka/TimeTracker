package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData;
import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class JiraIssueWorklogsPaginationTest {
    @Test
    public void returnsIndividualPagedWorklogsInNewestFirstOrder() throws Exception {
        var jira = new JiraWorklogs((method, path, _) -> {
            assertEquals("GET", method);
            if (path.equals("/myself")) return JsonParser.parseString("{\"accountId\":\"a\"}");
            if (path.equals("/issue/DEMO-1/worklog?maxResults=100&startAt=0")) {
                return JsonParser.parseString("""
                        {"startAt":0,"total":3,"worklogs":[
                        {"id":"1","started":"2026-12-01T08:30:00.000+0100","author":{"accountId":"a","displayName":"Alex"},"timeSpentSeconds":1800},
                        {"id":"2","started":"2026-12-02T08:30:00.000+0100","author":{"accountId":"b","displayName":"Alex"},"timeSpentSeconds":1200}]}
                        """);
            }
            assertEquals("/issue/DEMO-1/worklog?maxResults=100&startAt=2", path);
            return JsonParser.parseString("""
                    {"startAt":2,"total":3,"worklogs":[
                    {"id":"3","started":"2026-12-03T08:30:00.000+0100","author":{"accountId":"a","displayName":"Alex"},"timeSpentSeconds":900}]}
                    """);
        });
        var entries = jira.issueTimes().issueWorklogs("DEMO-1");
        assertEquals(3, entries.size());
        assertEquals(java.util.List.of(true, false, true), entries.stream().map(JiraIssueData.IssueWorklog::own).toList());
        assertEquals("Alex", entries.getFirst().author());
        assertEquals(java.time.OffsetDateTime.parse("2026-12-03T08:30:00+01:00"), entries.getFirst().started());
        assertEquals(java.util.List.of(900L, 1200L, 1800L),
                entries.stream().map(JiraIssueData.IssueWorklog::seconds).toList());
    }
}
