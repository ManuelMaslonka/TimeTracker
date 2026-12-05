package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;

public class JiraWorklogsTest {
    @Test
    public void readsTransitionsAndSubmitsTheSelectedTransitionId() throws Exception {
        var requests = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            requests.add(method + " " + path);
            if ("GET".equals(method)) {
                return json("""
                        {"transitions":[
                          {"id":"31","name":"Start work","to":{"name":"In Progress"},"fields":{}},
                          {"id":"42","name":"Resolve","to":{"name":"Done"},
                           "fields":{"resolution":{"required":true,"hasDefaultValue":false}}}
                        ]}
                        """);
            }
            assert json(body).getAsJsonObject("transition").get("id").getAsString().equals("31");
            return null;
        });
        var transitions = jira.issueTransitions("DEMO-1");
        assert transitions.getFirst().targetStatus().equals("In Progress");
        assert !transitions.getFirst().needsInput();
        assert transitions.getLast().needsInput();
        jira.transitionIssue("DEMO-1", transitions.getFirst());
        assert requests.equals(java.util.List.of("GET /issue/DEMO-1/transitions?expand=transitions.fields",
                "POST /issue/DEMO-1/transitions"));
    }

    @Test
    public void readsDashboardFieldsAndPassesThePaginationToken() throws Exception {
        var requests = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            assert method.equals("GET");
            assert body == null;
            requests.add(path);
            if (requests.size() == 1) {
                return json("""
                        {"issues":[{"key":"DEMO-1","fields":{"summary":"Sample","issuetype":{"name":"Task"},
                        "priority":null,"status":{"name":"Open"},"timeestimate":0}}],
                        "nextPageToken":"a+b"}
                        """);
            }
            return json("""
                    {"issues":[{"key":"DEMO-2","fields":{"summary":"Other","timeestimate":null}}]}
                    """);
        });
        String jql = "watcher = currentUser()";
        var first = jira.dashboardIssues(jql, null);
        assert first.issues().getFirst().equals(
                new JiraWorklogs.DashboardIssue("DEMO-1", "Sample", "Task", "", "Open", 0L));
        var second = jira.dashboardIssues(jql, first.nextToken());
        assert second.issues().getFirst().remainingSeconds() == null;
        assert second.nextToken() == null;
        assert requests.getFirst().contains("jql=watcher+%3D+currentUser%28%29");
        assert requests.getLast().endsWith("&nextPageToken=a%2Bb");
    }

    @Test
    public void sendsAndReadsWorklogRequests() throws Exception {
        var requests = new ArrayList<String>();
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var jira = new JiraWorklogs((method, path, body) -> {
            requests.add(path);
            if ("DELETE".equals(method)) {
                assert path.equals("/issue/DEMO-100/worklog/3?adjustEstimate=leave");
                assert body == null;
                return null;
            }
            if (body != null) {
                JsonObject sent = json(body);
                if ("POST".equals(method)) {
                    assert path.equals("/issue/DEMO-100/worklog?adjustEstimate=leave");
                    assert sent.get("timeSpentSeconds").getAsInt() == 2700;
                } else {
                    assert method.equals("PUT");
                    assert path.equals("/issue/DEMO-100/worklog/3?adjustEstimate=leave");
                    assert sent.get("timeSpentSeconds").getAsInt() == 5400;
                    assert !sent.has("comment") && !sent.has("visibility");
                }
                assert sent.get("started").getAsString().equals(
                        "POST".equals(method) ? "2026-12-01T18:15:00.000+0100" : "2026-12-01T17:30:00.000+0100");
                return json("{}");
            }
            if (path.equals("/myself")) {
                return json("{\"accountId\":\"self\"}");
            }
            if (path.startsWith("/search/jql?")) {
                assert path.contains("worklogAuthor") && path.contains("2026-11-29");
                if (path.contains("nextPageToken=two")) {
                    return json("{\"issues\":[]}");
                }
                return json("""
                        {"issues":[{"key":"DEMO-100","fields":{"summary":"Výkaz"}}],"nextPageToken":"two"}
                        """);
            }
            assert path.contains("startedAfter=") && path.contains("startedBefore=");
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
            assert path.contains("startAt=2");
            return json("""
                    {"total":3,"worklogs":[
                      {"id":"3","author":{"accountId":"self"},"started":"2026-12-01T12:00:00.000+0100",
                       "timeSpentSeconds":2700}
                    ]}
                    """);
        });
        var report = jira.report(WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday));
        var rows = report.issues();
        assert rows.size() == 1;
        assert report.total(monday).seconds() == 3600;
        assert report.total(null).seconds() == 6300;
        assert rows.getFirst().entries().size() == 2;
        assert requests.size() == 5;
        var create = new WorklogInterval(OffsetDateTime.parse("2026-12-01T18:15:00+01:00"),
                WorklogDuration.parse("45m"));
        jira.add("DEMO-100", create);
        assert requests.size() == 6;
        jira.update("DEMO-100", rows.getFirst().entries().getLast(),
                new WorklogInterval(OffsetDateTime.parse("2026-12-01T17:30:00+01:00"), WorklogDuration.parse("90m")));
        assert requests.size() == 7;
        jira.delete("DEMO-100", rows.getFirst().entries().getLast());
        assert requests.size() == 8;
        try {
            jira.delete("DEMO-100", new WorklogEntry("../3", OffsetDateTime.parse("2026-12-01T12:00:00+01:00"),
                    new WorklogDuration(60)));
            throw new AssertionError("Neplatné ID worklogu prešlo");
        } catch (IllegalArgumentException _) {
            assert requests.size() == 8;
        }
        try {
            JiraWorklogs.site("https://sample-team.atlassian.net@example.com");
            throw new AssertionError("URL s cudzím hostiteľom prešla");
        } catch (IllegalArgumentException _) {
            assert JiraWorklogs.site("https://sample-team.atlassian.net/").equals("https://sample-team.atlassian.net");
        }
        try {
            jira.add("../DEMO-100", create);
            throw new AssertionError("Neplatný ticket prešiel");
        } catch (IllegalArgumentException _) {
            assert requests.size() == 8;
        }
        var search = new JiraWorklogs((method, path, body) -> {
            assert "GET".equals(method) && body == null;
            assert path.startsWith("/search/jql?fields=summary&maxResults=30&jql=");
            String jql = java.net.URLDecoder.decode(path.substring(path.indexOf("jql=") + 4),
                    java.nio.charset.StandardCharsets.UTF_8);
            assert jql.equals("key = \"DEMO-100\"") || jql.equals("text ~ \"Test \\\"draft\\\"\" ORDER BY updated DESC");
            return json("{\"issues\":[{\"key\":\"DEMO-100\",\"fields\":{\"summary\":\"Draft\"}}]}");
        });
        assert search.findIssues("demo-100").getFirst().key().equals("DEMO-100");
        assert search.findIssues("Test \"draft\"").getFirst().summary().equals("Draft");
        var assignedRequests = new ArrayList<String>();
        var assigned = new JiraWorklogs((method, path, body) -> {
            assert "GET".equals(method) && body == null;
            assignedRequests.add(path);
            String decoded = java.net.URLDecoder.decode(path, java.nio.charset.StandardCharsets.UTF_8);
            assert decoded.contains("jql=assignee = currentUser() ORDER BY updated DESC, key ASC");
            if (assignedRequests.size() == 1) {
                assert !path.contains("nextPageToken");
                return json("""
                        {"issues":[{"key":"DEMO-100","fields":{"summary":"First"}}],
                         "nextPageToken":"page +/="}
                        """);
            }
            assert path.endsWith("&nextPageToken=page+%2B%2F%3D");
            return json("""
                    {"issues":[{"key":"DEMO-100","fields":{"summary":"First"}},
                               {"key":"DEMO-101","fields":{"summary":"Second"}}],"isLast":true}
                    """);
        });
        var assignedIssues = assigned.findIssues("  ");
        assert assignedRequests.size() == 2;
        assert assignedIssues.stream().map(match -> match.key()).toList()
                .equals(java.util.List.of("DEMO-100", "DEMO-101"));
        var repeatedPage = new JiraWorklogs((method, path, body) -> json("""
                {"issues":[],"nextPageToken":"same"}
                """));
        boolean rejectedRepeatedPage = false;
        try {
            repeatedPage.findIssues("demo");
            throw new AssertionError("Opakovaný token stránky prešiel");
        } catch (java.io.IOException _) {
            rejectedRepeatedPage = true;
        }
        assert rejectedRepeatedPage;
        var noRequests = new JiraWorklogs((method, path, body) -> {
            throw new AssertionError("Neplatný dopyt nemal odoslať požiadavku");
        });
        boolean rejectedLongQuery = false;
        try {
            noRequests.findIssues("x".repeat(121));
        } catch (IllegalArgumentException _) {
            rejectedLongQuery = true;
        }
        assert rejectedLongQuery;
        var sanitizedQuery = new JiraWorklogs((method, path, body) -> {
            String decoded = java.net.URLDecoder.decode(path, java.nio.charset.StandardCharsets.UTF_8);
            assert decoded.contains("text ~ \"first second\"");
            return json("{\"issues\":[]}");
        });
        assert sanitizedQuery.findIssues("first\nsecond").isEmpty();
        assertInvalidSites();
        assertReportSkipsIssuesWithoutMatchingEntries(monday);
    }

    @Test
    public void rejectsUnsupportedJiraSites() {
        for (String invalidSite : java.util.List.of("http://sample.atlassian.net", "https://sample.atlassian.net:443",
                "https://sample.atlassian.net/browse", "https://sample.atlassian.net?query=value")) {
            boolean rejected = false;
            try {
                JiraWorklogs.site(invalidSite);
            } catch (IllegalArgumentException _) {
                rejected = true;
            }
            assert rejected : invalidSite;
        }
    }

    private static void assertInvalidSites() {
        for (String invalidSite : java.util.List.of("http://sample.atlassian.net",
                "https://sample.atlassian.net:443", "https://sample.atlassian.net/browse",
                "https://sample.atlassian.net?query=value")) {
            boolean rejected = false;
            try {
                JiraWorklogs.site(invalidSite);
            } catch (IllegalArgumentException _) {
                rejected = true;
            }
            assert rejected : invalidSite;
        }
    }

    private static void assertReportSkipsIssuesWithoutMatchingEntries(LocalDate monday) throws Exception {
        var emptyReport = new JiraWorklogs((method, path, body) -> {
            if (path.equals("/myself")) {
                return json("{\"accountId\":\"self\"}");
            }
            if (path.startsWith("/search/jql?")) {
                return json("""
                        {"issues":[{"key":"DEMO-200","fields":{"summary":"No logs"}}]}
                        """);
            }
            return json("""
                    {"total":1,"worklogs":[
                      {"id":"1","author":{"accountId":"other"},"started":"2026-12-01T12:00:00.000+0100",
                       "timeSpentSeconds":600}
                    ]}
                    """);
        }).report(WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday));
        assert emptyReport.issues().isEmpty();
        assert emptyReport.total(null).seconds() == 0;
    }

    private static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }
}
