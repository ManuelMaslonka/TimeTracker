package com.maslonka.jiraworklog.infrastructure;


import com.google.gson.JsonObject;

import java.util.List;

import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

final class JiraWorklogFixture {
    private JiraWorklogFixture() {}

    static JiraWorklogs create(List<String> requests) {
        return new JiraWorklogs((method, path, body) -> {
            requests.add(path);
            if ("DELETE".equals(method) || body != null) return JiraWorklogWriteFixture.respond(method, path, body);
            return read(path);
        });
    }

    private static JsonObject read(String path) {
        if (path.equals("/myself")) return json("{\"accountId\":\"self\"}");
        if (path.startsWith("/search/jql?")) {
            assertTrue(path.contains("worklogAuthor") && path.contains("2026-11-29"));
            if (path.contains("nextPageToken=two")) {
                return json("{\"issues\":[]}");
            }
            return json("""
                    {"issues":[{"key":"DEMO-100","fields":{"summary":"Výkaz","issuetype":{"name":"Bug"}}}],"nextPageToken":"two"}
                    """);
        }
        assertTrue(path.contains("startedAfter=") && path.contains("startedBefore="));
        if (path.contains("startAt=0")) {
            return json("""
                    {"total":3,"worklogs":[
                      {"id":"1","author":{"accountId":"self"},"started":"2026-11-29T23:30:00.000+0000",
                       "timeSpentSeconds":3600},
                      {"id":"2","author":{"accountId":"other"},"started":"2026-11-30T12:00:00.000+0100",
                       "timeSpentSeconds":999}
                    ]}
                    """);
        }
        assertTrue(path.contains("startAt=2"));
        return json("""
                {"total":3,"worklogs":[
                  {"id":"3","author":{"accountId":"self"},"started":"2026-12-01T12:00:00.000+0100",
                   "timeSpentSeconds":2700}
                ]}
                """);
    }
}
