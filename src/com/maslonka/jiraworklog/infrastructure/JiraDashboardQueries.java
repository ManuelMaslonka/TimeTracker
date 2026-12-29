package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogReport;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraDashboardQueries {
    private final JiraTransport transport;

    JiraDashboardQueries(JiraTransport transport) { this.transport = transport; }

    public IssuePage dashboardIssues(String jql, String token) throws IOException, InterruptedException {
        var page = transport.readObject(searchPath(jql, 30, token, "summary,issuetype,priority,status,timeestimate,assignee"));
        var issues = new ArrayList<DashboardIssue>();
        for (JsonElement element : page.getAsJsonArray(ISSUES_FIELD)) {
            var issue = element.getAsJsonObject();
            var fields = issue.getAsJsonObject(FIELDS_FIELD);
            var estimate = fields.get("timeestimate");
            String key = issue.get("key").getAsString();
            WorklogReport.validateIssueKey(key);
            issues.add(new DashboardIssue(key, fields.get(SUMMARY_FIELD).getAsString(),
                    fieldName(fields, "issuetype"), fieldName(fields, "priority"), fieldName(fields, "status"),
                    estimate == null || estimate.isJsonNull() ? null : estimate.getAsLong(),
                    assigneeName(fields), JiraIssueDetails.statusCategory(fields)));
        }
        var next = nextPageToken(page);
        return new IssuePage(List.copyOf(issues), next == null || next.isBlank() || next.equals(token) ? null : next);
    }

    private static String assigneeName(JsonObject fields) {
        var value = fields.get("assignee");
        return value == null || value.isJsonNull() ? "" : JiraIssueFields.value(value.getAsJsonObject(), DISPLAY_NAME_FIELD);
    }
}
