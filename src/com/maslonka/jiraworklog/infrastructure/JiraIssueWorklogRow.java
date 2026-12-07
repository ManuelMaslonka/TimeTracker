package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import java.time.OffsetDateTime;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraIssueWorklogRow {
    private JiraIssueWorklogRow() {}

    static IssueWorklog read(JsonObject log, String id, String account) {
        var author = log.getAsJsonObject("author");
        String name = author == null ? "" : JiraIssueFields.value(author, DISPLAY_NAME_FIELD);
        String authorId = author == null ? "" : JiraIssueFields.value(author, ACCOUNT_ID_FIELD);
        var started = OffsetDateTime.parse(log.get(STARTED_FIELD).getAsString(), JIRA_DATE);
        return new IssueWorklog(id, name, authorId, started, log.get(SECONDS_FIELD).getAsLong(),
                !account.isBlank() && account.equals(authorId));
    }
}
