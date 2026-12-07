package com.maslonka.jiraworklog.infrastructure;


import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

public class JiraIssueSearchTest {
    @Test
    public void searchesIssuesAndFollowsPageTokens() throws Exception {
        var search = new JiraWorklogs((method, path, body) -> {
            assertTrue("GET".equals(method) && body == null);
            assertTrue(path.startsWith("/search/jql?fields=summary&maxResults=30&jql="));
            String jql = java.net.URLDecoder.decode(path.substring(path.indexOf("jql=") + 4),
                    java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(java.util.List.of("key = \"DEMO-100\"", "text ~ \"Test \\\"draft\\\"\" ORDER BY updated DESC").contains(jql));
            return json("{\"issues\":[{\"key\":\"DEMO-100\",\"fields\":{\"summary\":\"Draft\"}}]}");
        });
        assertEquals("DEMO-100", search.findIssues("demo-100").getFirst().key());
        assertEquals("Draft", search.findIssues("Test \"draft\"").getFirst().summary());
        var assignedRequests = new ArrayList<String>();
        var assigned = new JiraWorklogs((method, path, body) -> {
            assertTrue("GET".equals(method) && body == null);
            assignedRequests.add(path);
            String decoded = java.net.URLDecoder.decode(path, java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(decoded.contains("jql=assignee = currentUser() ORDER BY updated DESC, key ASC"));
            if (assignedRequests.size() == 1) {
                assertFalse(path.contains("nextPageToken"));
                return json("""
                        {"issues":[{"key":"DEMO-100","fields":{"summary":"First"}}],
                         "nextPageToken":"page +/="}
                        """);
            }
            assertTrue(path.endsWith("&nextPageToken=page+%2B%2F%3D"));
            return json("""
                    {"issues":[{"key":"DEMO-100","fields":{"summary":"First"}},
                               {"key":"DEMO-101","fields":{"summary":"Second"}}],"isLast":true}
                    """);
        });
        var assignedIssues = assigned.findIssues("  ");
        assertEquals(2, assignedRequests.size());
        assertEquals(java.util.List.of("DEMO-100", "DEMO-101"),
                assignedIssues.stream().map(com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch::key).toList());
    }
}
