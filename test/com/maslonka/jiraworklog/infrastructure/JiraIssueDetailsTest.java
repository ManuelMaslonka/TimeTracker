package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraIssueDetailsTest {
    @Test
    public void readsIssueDescriptionSeverityAndAllCommentPages() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("GET", method);
            if (path.equals("/issue/DEMO-1?fields=*all&expand=names")) {
                return JsonParser.parseString("""
                        {"key":"DEMO-1","names":{"customfield_10042":"Severity"},"fields":{
                           "summary":"Example","customfield_10042":{"value":"Critical"},
                           "assignee":{"displayName":"Sample User"},
                           "description":{"type":"doc","content":[
                             {"type":"heading","content":[{"type":"text","text":"Steps"}]},
                             {"type":"paragraph","content":[{"type":"text","text":"Guide","marks":[
                                {"type":"link","attrs":{"href":"https://example.com/guide"}}]}]},
                             {"type":"orderedList","attrs":{"order":3},"content":[
                                {"type":"listItem","content":[{"type":"paragraph","content":[
                                   {"type":"text","text":"Important","marks":[{"type":"strong"}]}]}]},
                                {"type":"listItem","content":[{"type":"paragraph","content":[
                                   {"type":"text","text":"Next step"}]}]}]}]}}}
                        """);
            }
            if (path.endsWith("startAt=0")) {
                return JsonParser.parseString("""
                        {"startAt":0,"total":2,"comments":[{"author":{"displayName":"First"},"body":"Note 1"}]}
                        """);
            }
            assertTrue(path.endsWith("startAt=1"));
            return JsonParser.parseString("""
                    {"startAt":1,"total":2,"comments":[{"author":{"displayName":"Second"},"body":"Note 2"}]}
                    """);
        });
        var issue = jira.issueDetails("DEMO-1");
        assertEquals("Critical", issue.severity());
        assertEquals("Sample User", issue.assignee());
        assertEquals("# Steps\nGuide (https://example.com/guide)\n3. **Important**\n4. Next step", issue.description());
        assertEquals(2, issue.comments().size());
        assertEquals("Note 2", issue.comments().getLast().body());
    }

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
        var users = jira.assignableUsers("DEMO-1", "A&B");
        assertEquals(1, users.size());
        assertEquals("A&B", users.getFirst().toString());
        jira.assignIssue("DEMO-1", users.getFirst());
    }
}
