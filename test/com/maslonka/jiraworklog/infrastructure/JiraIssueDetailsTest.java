package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraIssueDetailsTest {
    @Test
    public void readsParentEpicAndBothDirectionsOfIssueLinks() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            if (path.contains("/comment?")) {
                return JsonParser.parseString("{\"startAt\":0,\"total\":0,\"comments\":[]}");
            }
            return JsonParser.parseString("""
                    {"key":"DEMO-2","fields":{
                        "parent":{"key":"DEMO-1","fields":{"summary":"Rollout","issuetype":{"hierarchyLevel":1}}},
                        "issuelinks":[
                          {"type":{"outward":"blocks","inward":"is blocked by"},"outwardIssue":{"key":"OPS-1","fields":{"summary":"First"}}},
                          {"type":{"outward":"blocks","inward":"is blocked by"},"inwardIssue":{"key":"OPS-2","fields":{"summary":"Second"}}}],
                        "subtasks":[{"key":"DEMO-3","fields":{"summary":"Check"}}]}}
                    """);
        });
        var connections = jira.issueDetails("DEMO-2").connections();
        assertTrue(connections.parentIsEpic());
        assertEquals("DEMO-1", connections.parent().key());
        assertEquals("blocks", connections.links().getFirst().relationship());
        assertEquals("is blocked by", connections.links().getLast().relationship());
        assertEquals("DEMO-3", connections.subtasks().getFirst().key());
    }

    @Test
    public void loadsEpicChildrenAcrossSearchPages() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("GET", method);
            assertTrue(path.contains("jql=parent+%3D+%22DEMO-1%22"));
            if (path.endsWith("nextPageToken=more")) {
                return JsonParser.parseString("""
                        {"issues":[{"key":"DEMO-3","fields":{"summary":"Second","status":{"name":"Done"}}}]}
                        """);
            }
            return JsonParser.parseString("""
                    {"issues":[{"key":"DEMO-2","fields":{"summary":"First","status":{"name":"Open"}}}],"nextPageToken":"more"}
                    """);
        });
        var children = jira.epicChildren("DEMO-1");
        assertEquals(2, children.size());
        assertEquals("DEMO-2", children.getFirst().key());
        assertEquals("Done", children.getLast().status());
    }

    @Test
    public void postsPlainCommentAsAdfWithoutLosingBlankLines() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("POST", method);
            assertEquals("/issue/DEMO-1/comment", path);
            var document = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("body");
            assertEquals("doc", document.get("type").getAsString());
            assertEquals(1, document.get("version").getAsInt());
            var lines = document.getAsJsonArray("content");
            assertEquals(3, lines.size());
            assertTrue(lines.get(1).getAsJsonObject().getAsJsonArray("content").isEmpty());
            assertEquals("Next", lines.get(2).getAsJsonObject().getAsJsonArray("content").get(0)
                    .getAsJsonObject().get("text").getAsString());
            return null;
        });
        jira.addComment("DEMO-1", "First\n\nNext");
    }

    @Test
    public void returnsIndividualPagedWorklogsInNewestFirstOrder() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("GET", method);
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
        var entries = jira.issueWorklogs("DEMO-1");
        assertEquals(3, entries.size());
        assertEquals("Alex", entries.getFirst().author());
        assertEquals(java.time.OffsetDateTime.parse("2026-12-03T08:30:00+01:00"), entries.getFirst().started());
        assertEquals(java.util.List.of(900L, 1200L, 1800L),
                entries.stream().map(JiraWorklogs.IssueWorklog::seconds).toList());
    }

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
