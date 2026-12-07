package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraReportEntryFilter {
    private JiraReportEntryFilter() {}

    static void add(JsonArray worklogs, String account, LocalDate first, LocalDate end,
                                    List<WorklogEntry> entries) {
        for (JsonElement element : worklogs) {
            var log = element.getAsJsonObject();
            var author = log.getAsJsonObject("author");
            if (author.has(ACCOUNT_ID_FIELD) && account.equals(author.get(ACCOUNT_ID_FIELD).getAsString())) {
                var entry = new WorklogEntry(log.get("id").getAsString(),
                        OffsetDateTime.parse(log.get(STARTED_FIELD).getAsString(), JIRA_DATE),
                        new WorklogDuration(log.get(SECONDS_FIELD).getAsLong()));
                if (!entry.day().isBefore(first) && entry.day().isBefore(end)) {
                    entries.add(entry);
                }
            }
        }
    }
}
