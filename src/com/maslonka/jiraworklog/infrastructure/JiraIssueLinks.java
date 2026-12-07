package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueLink;

import java.util.ArrayList;
import java.util.List;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueRelationships.object;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueRelationships.reference;

final class JiraIssueLinks {
    private JiraIssueLinks() {}

    static List<IssueLink> read(JsonObject fields) {
        var links = new ArrayList<IssueLink>();
        if (fields.get("issuelinks") instanceof com.google.gson.JsonArray entries) {
            for (var element : entries) {
                var link = element.getAsJsonObject();
                var type = object(link, "type");
                if (link.get("outwardIssue") instanceof JsonObject issue) {
                    addLink(links, type, "outward", issue);
                }
                if (link.get("inwardIssue") instanceof JsonObject issue) {
                    addLink(links, type, "inward", issue);
                }
            }
        }
        return links;
    }

    private static void addLink(List<IssueLink> links, JsonObject type, String direction, JsonObject issue) {
        var reference = reference(issue);
        if (reference != null) {
            String label = value(type, direction);
            links.add(new IssueLink(label.isBlank() ? value(type, "name") : label, reference));
        }
    }
}
