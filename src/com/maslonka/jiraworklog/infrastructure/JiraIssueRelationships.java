package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueConnections;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;

import java.util.ArrayList;
import java.util.List;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;

final class JiraIssueRelationships {
    private JiraIssueRelationships() {}

    static IssueConnections read(JsonObject fields) {
        var parent = object(fields, "parent");
        var links = JiraIssueLinks.read(fields);
        var subtasks = new ArrayList<IssueReference>();
        if (fields.get("subtasks") instanceof com.google.gson.JsonArray entries) {
            for (var element : entries) {
                var reference = reference(element.getAsJsonObject());
                if (reference != null) subtasks.add(reference);
            }
        }
        return new IssueConnections(reference(parent), isEpic(object(parent, "fields")), isEpic(fields),
                List.copyOf(links), List.copyOf(subtasks));
    }

    static IssueReference reference(JsonObject issue) {
        String key = value(issue, "key");
        if (!key.matches("[A-Z][A-Z0-9_]*-[1-9]\\d*")) return null;
        var fields = object(issue, "fields");
        return new IssueReference(key, value(fields, "summary"), value(fields, "status"));
    }

    static JsonObject object(JsonObject parent, String key) {
        return parent.get(key) instanceof JsonObject child ? child : new JsonObject();
    }

    private static boolean isEpic(JsonObject fields) {
        var type = object(fields, "issuetype");
        String level = value(type, "hierarchyLevel");
        return level.isBlank() ? "Epic".equalsIgnoreCase(value(type, "name")) : "1".equals(level);
    }
}
