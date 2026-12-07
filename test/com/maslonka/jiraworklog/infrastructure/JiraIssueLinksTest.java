package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraIssueLinksTest {
    @Test
    public void readsParentEpicAndBothDirectionsOfIssueLinks() throws Exception {
        var jira = new JiraWorklogs((_, path, _) -> {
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
        var connections = jira.issues().issueDetails("DEMO-2").connections();
        assertTrue(connections.parentIsEpic());
        assertEquals("DEMO-1", connections.parent().key());
        assertEquals("blocks", connections.links().getFirst().relationship());
        assertEquals("is blocked by", connections.links().getLast().relationship());
        assertEquals("DEMO-3", connections.subtasks().getFirst().key());
    }
}
