package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;

final class JiraAdfInline {
    private JiraAdfInline() {}

    static void append(JsonObject node, String type, JsonObject attrs, StringBuilder result) {
        String text = value(node, "text");
        var marks = node.getAsJsonArray("marks");
        boolean strong = !text.isBlank() && marks != null && marks.asList().stream()
                .anyMatch(mark -> "strong".equals(value(mark.getAsJsonObject(), "type")));
        if (strong) result.append("**");
        result.append(text);
        if (strong) result.append("**");
        if (attrs != null) {
            var label = switch (type) {
                case "inlineCard" -> value(attrs, "url");
                case "mention", "emoji" -> value(attrs, "text");
                case "media" -> value(attrs, "alt");
                default -> "";
            };
            result.append(label);
        }
        if (marks != null) {
            for (var mark : marks) {
                var data = mark.getAsJsonObject();
                if ("link".equals(value(data, "type")) && data.has("attrs")) {
                    String href = value(data.getAsJsonObject("attrs"), "href");
                    if (!href.isBlank() && !href.equals(value(node, "text"))) result.append(" (").append(href).append(')');
                }
            }
        }
    }
}
