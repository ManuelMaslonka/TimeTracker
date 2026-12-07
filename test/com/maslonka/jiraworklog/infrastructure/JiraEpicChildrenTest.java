package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraEpicChildrenTest {
    @Test
    public void loadsEpicChildrenAcrossSearchPages() throws Exception {
        var jira = new JiraWorklogs((method, path, _) -> {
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
        var children = jira.issues().epicChildren("DEMO-1");
        assertEquals(2, children.size());
        assertEquals("DEMO-2", children.getFirst().key());
        assertEquals("Done", children.getLast().status());
    }
}
