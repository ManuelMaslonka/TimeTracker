package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;

import java.io.IOException;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.*;

final class JiraIssueDetails {
    private JiraIssueDetails() {}

    static IssueDetails read(JiraTransport transport, String path) throws IOException, InterruptedException {
        var issue = transport.request("GET", path + "?fields=*all&expand=names", null).getAsJsonObject();
        var fields = issue.getAsJsonObject("fields");
        return new IssueDetails(value(issue, "key"), value(fields, "summary"), JiraAdf.plainText(fields.get("description")),
                value(fields, "issuetype"), value(fields, "priority"), value(fields, "status"), statusCategory(fields), value(fields, "assignee"),
                severity(issue.getAsJsonObject("names"), fields), value(fields, "reporter"), value(fields, "created"),
                value(fields, "labels"), value(fields, "components"), value(fields, "fixVersions"),
                JiraIssueComments.read(transport, path), seconds(fields, "timeoriginalestimate"), seconds(fields, "timeestimate"), JiraIssueRelationships.read(fields), seconds(fields, "timespent"), JiraImageAttachment.read(fields), JiraWatchRequests.state(fields));
    }

    private static Long seconds(JsonObject fields, String field) {
        var value = fields.get(field);
        return value == null || value.isJsonNull() ? null : value.getAsLong();
    }

    private static String statusCategory(JsonObject fields) {
        if (fields.get("status") instanceof JsonObject status
                && status.get("statusCategory") instanceof JsonObject category) {
            return value(category, "key");
        }
        return "";
    }

}
