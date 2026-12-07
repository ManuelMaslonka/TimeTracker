package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class JiraIssueEstimateRequestTest {
    @Test
    public void updatesOnlyTheRequestedEstimate() throws Exception {
        var requests = new java.util.ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            requests.add(method + " " + path);
            if ("GET".equals(method)) return JsonParser.parseString("{\"fields\":{\"timetracking\":{}}}");
            var change = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("update")
                    .getAsJsonArray("timetracking").get(0).getAsJsonObject().getAsJsonObject("edit");
            assertEquals("90m", change.get("remainingEstimate").getAsString());
            assertFalse(change.has("originalEstimate"));
            return null;
        });
        assertTrue(jira.estimates().canEditEstimates("DEMO-1"));
        jira.estimates().updateEstimates("DEMO-1", null, "90m");
        assertEquals(java.util.List.of("GET /issue/DEMO-1/editmeta", "PUT /issue/DEMO-1"), requests);
    }
}
