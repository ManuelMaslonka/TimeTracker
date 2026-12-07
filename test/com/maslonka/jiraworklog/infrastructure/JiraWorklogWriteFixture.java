package com.maslonka.jiraworklog.infrastructure;


import com.google.gson.JsonObject;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

final class JiraWorklogWriteFixture {
    private JiraWorklogWriteFixture() {}

    static JsonObject respond(String method, String path, String body) {
        if ("DELETE".equals(method)) {
            assertEquals("/issue/DEMO-100/worklog/3?adjustEstimate=leave", path);
            assertNull(body);
            return null;
        }
            JsonObject sent = json(body);
        if ("POST".equals(method)) {
            assertEquals("/issue/DEMO-100/worklog?adjustEstimate=leave", path);
            assertEquals(2700, sent.get("timeSpentSeconds").getAsInt());
        } else {
            assertEquals("PUT", method);
            assertEquals("/issue/DEMO-100/worklog/3?adjustEstimate=leave", path);
            assertEquals(5400, sent.get("timeSpentSeconds").getAsInt());
            assertTrue(!sent.has("comment") && !sent.has("visibility"));
        }
        assertEquals("POST".equals(method) ? "2026-12-01T18:15:00.000+0100" : "2026-12-01T17:30:00.000+0100", sent.get("started").getAsString());
        return json("{}");
    }
}
