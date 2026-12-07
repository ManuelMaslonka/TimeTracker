package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueComment;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs.IssueDetails;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class JiraIssueDetails {
    private static final Set<String> BLOCKS = Set.of("paragraph", "heading", "listItem", "codeBlock",
            "blockquote", "tableRow", "rule", "hardBreak");

    private JiraIssueDetails() {}

    static IssueDetails read(JiraWorklogs.Transport transport, String path) throws IOException, InterruptedException {
        var issue = transport.request("GET", path + "?fields=*all&expand=names", null).getAsJsonObject();
        var fields = issue.getAsJsonObject("fields");
        return new IssueDetails(value(issue, "key"), value(fields, "summary"), plainText(fields.get("description")),
                value(fields, "issuetype"), value(fields, "priority"), value(fields, "status"), statusCategory(fields), value(fields, "assignee"),
                severity(issue.getAsJsonObject("names"), fields), value(fields, "reporter"), value(fields, "created"),
                value(fields, "labels"), value(fields, "components"), comments(transport, path));
    }

    private static String statusCategory(JsonObject fields) {
        if (fields.get("status") instanceof JsonObject status
                && status.get("statusCategory") instanceof JsonObject category) {
            return value(category, "key");
        }
        return "";
    }

    private static List<IssueComment> comments(JiraWorklogs.Transport transport, String path)
            throws IOException, InterruptedException {
        var comments = new ArrayList<IssueComment>();
        int start = 0;
        while (true) {
            var page = transport.request("GET", path + "/comment?maxResults=100&startAt=" + start, null).getAsJsonObject();
            var items = page.getAsJsonArray("comments");
            if (page.has("startAt") && page.get("startAt").getAsInt() != start) {
                throw new IOException("Unexpected Jira comment page");
            }
            for (var item : items) {
                var comment = item.getAsJsonObject();
                comments.add(new IssueComment(value(comment, "author"), value(comment, "created"),
                        plainText(comment.get("body"))));
            }
            start += items.size();
            if (start >= page.get("total").getAsInt()) {
                return List.copyOf(comments);
            }
            if (items.isEmpty()) {
                throw new IOException("Incomplete Jira comment page");
            }
        }
    }

    private static String severity(JsonObject names, JsonObject fields) {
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

    private static String plainText(JsonElement value) {
        var result = new StringBuilder();
        appendText(value, result);
        return result.toString().strip();
    }

    private static void appendText(JsonElement value, StringBuilder result) {
        appendText(value, result, true);
    }

    private static void appendText(JsonElement value, StringBuilder result, boolean bullet) {
        if (value == null || value.isJsonNull()) return;
        if (value.isJsonPrimitive()) {
            result.append(value.getAsString());
            return;
        }
        var node = value.getAsJsonObject();
        String type = value(node, "type");
        if (bullet && "listItem".equals(type)) result.append("• ");
        if ("heading".equals(type)) result.append("# ");
        String text = value(node, "text");
        var marks = node.getAsJsonArray("marks");
        boolean strong = !text.isBlank() && marks != null && marks.asList().stream()
                .anyMatch(mark -> "strong".equals(value(mark.getAsJsonObject(), "type")));
        if (strong) result.append("**");
        result.append(text);
        if (strong) result.append("**");
        var attrs = node.getAsJsonObject("attrs");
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
        var children = node.getAsJsonArray("content");
        if (children != null && "orderedList".equals(type)) {
            int number = attrs != null && attrs.has("order") ? attrs.get("order").getAsInt() : 1;
            for (var child : children) {
                result.append(number++).append(". ");
                appendText(child, result, false);
            }
        } else if (children != null) {
            children.forEach(child -> appendText(child, result));
        }
        if (BLOCKS.contains(type) && ("hardBreak".equals(type) || result.isEmpty() || result.charAt(result.length() - 1) != '\n')) {
            result.append('\n');
        }
        if ("tableCell".equals(type) || "tableHeader".equals(type)) result.append('\t');
    }
}
