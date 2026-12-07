package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;

import org.junit.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class JiraWorklogValidationTest {
    @Test
    public void rejectsInvalidWorklogRequestsBeforeSendingThem() throws Exception {
        var requests = new ArrayList<String>();
        var jira = JiraWorklogFixture.create(requests);
        var create = new WorklogInterval(OffsetDateTime.parse("2026-12-01T18:15:00+01:00"),
                WorklogDuration.parse("45m"));
        try {
            jira.delete("DEMO-100", new WorklogEntry("../3", OffsetDateTime.parse("2026-12-01T12:00:00+01:00"),
                    new WorklogDuration(60)));
            throw new AssertionError("Neplatné ID worklogu prešlo");
        } catch (IllegalArgumentException _) {
            assertTrue(requests.isEmpty());
        }
        try {
            JiraWorklogs.site("https://sample-team.atlassian.net@example.com");
            throw new AssertionError("URL s cudzím hostiteľom prešla");
        } catch (IllegalArgumentException _) {
            assertEquals("https://sample-team.atlassian.net", JiraWorklogs.site("https://sample-team.atlassian.net/"));
        }
        try {
            jira.add("../DEMO-100", create);
            throw new AssertionError("Neplatný ticket prešiel");
        } catch (IllegalArgumentException _) {
            assertTrue(requests.isEmpty());
        }
    }
}
