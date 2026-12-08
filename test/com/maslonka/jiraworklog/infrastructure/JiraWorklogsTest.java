package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import org.junit.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;


public class JiraWorklogsTest {
    @Test
    public void sendsAndReadsWorklogRequests() throws Exception {
        var requests = new ArrayList<String>();
        LocalDate monday = LocalDate.of(2026, 11, 30);
        var jira = JiraWorklogFixture.create(requests);
        var report = jira.report(WorklogPeriod.current(WorklogPeriod.Mode.WEEK, monday));
        assertEquals("Bug", report.issues().getFirst().type());
        var rows = report.issues();
        assertEquals(1, rows.size());
        assertEquals(3600, report.total(monday).seconds());
        assertEquals(6300, report.total(null).seconds());
        assertEquals(2, rows.getFirst().entries().size());
        assertEquals(5, requests.size());
        var create = new WorklogInterval(OffsetDateTime.parse("2026-12-01T18:15:00+01:00"),
                WorklogDuration.parse("45m"));
        jira.add("DEMO-100", create);
        assertEquals(6, requests.size());
        jira.update("DEMO-100", rows.getFirst().entries().getLast(),
                new WorklogInterval(OffsetDateTime.parse("2026-12-01T17:30:00+01:00"), WorklogDuration.parse("90m")));
        assertEquals(7, requests.size());
        jira.delete("DEMO-100", rows.getFirst().entries().getLast());
        assertEquals(8, requests.size());
    }
}
