package com.maslonka.jiraworklog.infrastructure;


import org.junit.Test;


import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

public class JiraIssueSearchValidationTest {
    @Test
    public void rejectsInvalidSearches() throws Exception {
        var repeatedPage = new JiraWorklogs((_, _, _) -> json("""
                {"issues":[],"nextPageToken":"same"}
                """));
        org.junit.Assert.assertThrows(java.io.IOException.class, () -> repeatedPage.findIssues("demo"));
        var noRequests = new JiraWorklogs((_, _, _) -> {
            throw new AssertionError("Neplatný dopyt nemal odoslať požiadavku");
        });
        boolean rejectedLongQuery = false;
        try {
            noRequests.findIssues("x".repeat(121));
        } catch (IllegalArgumentException _) {
            rejectedLongQuery = true;
        }
        assertTrue(rejectedLongQuery);
        var sanitizedQuery = new JiraWorklogs((_, path, _) -> {
            String decoded = java.net.URLDecoder.decode(path, java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(decoded.contains("text ~ \"first second\""));
            return json("{\"issues\":[]}");
        });
        assertTrue(sanitizedQuery.findIssues("first\nsecond").isEmpty());
    }
}
