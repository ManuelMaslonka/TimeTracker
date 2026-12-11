package com.maslonka.jiraworklog.infrastructure;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;
import static org.junit.Assert.*;

public class JiraWatchRequestsTest {
    @Test
    public void updatesOnlyTheAuthenticatedAccount() throws Exception {
        var requests = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            if (path.equals("/myself")) return json("{\"accountId\":\"test:123\"}");
            requests.add(method + " " + path + " " + body);
            return null;
        });
        jira.issues().watch("DEMO-1", true);
        jira.issues().watch("DEMO-1", false);
        assertEquals(List.of("POST /issue/DEMO-1/watchers \"test:123\"",
                "DELETE /issue/DEMO-1/watchers?accountId=test%3A123 null"), requests);
        assertEquals(Boolean.TRUE, JiraWatchRequests.state(json("{\"watches\":{\"isWatching\":true}}").getAsJsonObject()));
        assertNull(JiraWatchRequests.state(json("{}").getAsJsonObject()));
    }
}
