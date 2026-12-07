package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class JiraIssueFields {
    private JiraIssueFields() {}

    static String severity(JsonObject names, JsonObject fields) {
        if (names != null) {
            for (var entry : names.entrySet()) {
                String name = display(entry.getValue());
                if (Set.of("severity", "závažnosť", "závažnost").stream().anyMatch(name::equalsIgnoreCase)) {
                    String severity = value(fields, entry.getKey());
                    if (!severity.isBlank()) return severity;
                }
            }
        }
        return value(fields, "severity");
    }

    static String value(JsonObject object, String key) {
        return display(object.get(key));
    }

    private static String display(JsonElement value) {
        if (value == null || value.isJsonNull()) return "";
        if (value.isJsonPrimitive()) return value.getAsString();
        if (value.isJsonArray()) {
            var values = new ArrayList<String>();
            value.getAsJsonArray().forEach(item -> values.add(display(item)));
            return String.join(", ", values);
        }
        var object = value.getAsJsonObject();
        for (var key : List.of("displayName", "name", "value")) {
            if (object.has(key)) return value(object, key);
        }
        return "";
    }
}
