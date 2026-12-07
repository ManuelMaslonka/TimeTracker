package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class JiraAssigneeRequestTest {
    @Test
    public void searchesAssignablePeopleAndAssignsByAccountId() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            if ("GET".equals(method)) {
                assertEquals("/user/assignable/search?issueKey=DEMO-1&maxResults=50&query=A%26B", path);
                return JsonParser.parseString("""
                        [{"accountId":"first","active":true,"displayName":"A&B"},
                         {"accountId":"second","active":false,"displayName":"Former User"}]
                        """);
            }
            assertEquals("PUT", method);
            assertEquals("/issue/DEMO-1/assignee", path);
            assertEquals("first", JsonParser.parseString(body).getAsJsonObject().get("accountId").getAsString());
            return null;
        });
        var users = jira.assignees().assignableUsers("DEMO-1", "A&B");
        assertEquals(1, users.size());
        assertEquals("A&B", users.getFirst().toString());
        jira.assignees().assignIssue("DEMO-1", users.getFirst());
    }
}
