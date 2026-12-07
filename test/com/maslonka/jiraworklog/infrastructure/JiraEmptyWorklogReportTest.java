package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogPeriod;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

public class JiraEmptyWorklogReportTest {
    @Test
    public void skipsIssuesWithoutMatchingEntries() throws Exception {
        var monday = LocalDate.of(2026, 11, 30);
        var emptyReport = new JiraWorklogs((_, path, _) -> {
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
        assertTrue(emptyReport.issues().isEmpty());
        assertEquals(0, emptyReport.total(null).seconds());
    }
}
