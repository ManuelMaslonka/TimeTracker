package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogReport;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraReportIssues {
    private JiraReportIssues() {}

    static void add(JiraTransport transport, JsonArray pageIssues, String account, LocalDate first, LocalDate end,
                                 List<WorklogReport.Issue> rows, Set<String> issues)
            throws IOException, InterruptedException {
        for (JsonElement element : pageIssues) {
            var issue = element.getAsJsonObject();
            String key = issue.get("key").getAsString();
            if (issues.add(key)) {
                var fields = issue.getAsJsonObject(FIELDS_FIELD);
                String summary = fields.get(SUMMARY_FIELD).getAsString();
                var logs = new JiraReportEntries(transport).read(key, account, first, end);
                if (!logs.isEmpty()) {
                    rows.add(new WorklogReport.Issue(key, summary, fieldName(fields, "issuetype"), logs));
                }
            }
        }
    }
}
