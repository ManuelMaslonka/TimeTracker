package com.maslonka.jiraworklog.ui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class IssueDescriptionStyle {
    private static final Gson JSON = new Gson();
    private static final Pattern MARKS = Pattern.compile("\\*\\*([^*]+)\\*\\*|\\*([^*]+)\\*|`([^`]+)`");

    private IssueDescriptionStyle() {}

    static JsonObject block(String line) {
        if (line.startsWith("# ") && line.length() > 2) {
            return JSON.toJsonTree(Map.of("type", "heading", "attrs", Map.of("level", 2),
                    "content", inline(line.substring(2)))).getAsJsonObject();
        }
        if (line.startsWith("> ") && line.length() > 2) {
            return JSON.toJsonTree(Map.of("type", "blockquote", "content", List.of(paragraph(line.substring(2))))).getAsJsonObject();
        }
        return paragraph(line);
    }

    private static JsonObject paragraph(String line) {
        return JSON.toJsonTree(Map.of("type", "paragraph", "content", inline(line))).getAsJsonObject();
    }

    private static List<Map<String, Object>> inline(String line) {
        var nodes = new ArrayList<Map<String, Object>>();
        var match = MARKS.matcher(line);
        int start = 0;
        while (match.find()) {
            if (start < match.start()) nodes.add(Map.of("type", "text", "text", line.substring(start, match.start())));
            int group = match.group(1) != null ? 1 : match.group(2) != null ? 2 : 3;
            String mark = switch (group) { case 1 -> "strong"; case 2 -> "em"; default -> "code"; };
            nodes.add(Map.of("type", "text", "text", match.group(group), "marks", List.of(Map.of("type", mark))));
            start = match.end();
        }
        if (start < line.length()) nodes.add(Map.of("type", "text", "text", line.substring(start)));
        return nodes;
    }
}
