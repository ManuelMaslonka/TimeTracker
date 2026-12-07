package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import java.io.IOException;
import java.util.Map;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraWorklogChanges {
    private final JiraTransport transport;

    JiraWorklogChanges(JiraTransport transport) { this.transport = transport; }

    public void add(String key, WorklogInterval interval) throws IOException, InterruptedException {
        transport.request("POST", issuePath(key) + "?adjustEstimate=leave", intervalBody(interval));
    }

    public void update(String key, WorklogEntry entry, WorklogInterval interval) throws IOException, InterruptedException {
        transport.request("PUT", editPath(key, entry), intervalBody(interval));
    }

    private static String intervalBody(WorklogInterval interval) {
        return GSON.toJson(Map.of(STARTED_FIELD, interval.start().format(JIRA_DATE),
                SECONDS_FIELD, interval.duration().seconds()));
    }

    public void delete(String key, WorklogEntry entry) throws IOException, InterruptedException {
        transport.request("DELETE", editPath(key, entry), null);
    }

    private static String editPath(String key, WorklogEntry entry) {
        if (!entry.id().matches("\\d+")) {
            throw new IllegalArgumentException(text("invalid.worklog.id"));
        }
        return issuePath(key) + "/" + entry.id() + "?adjustEstimate=leave";
    }
}
