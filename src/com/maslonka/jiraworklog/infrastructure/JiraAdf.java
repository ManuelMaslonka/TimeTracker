package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;

import java.util.Set;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;

public final class JiraAdf {
    private JiraAdf() {}

    private static final Set<String> BLOCKS = Set.of("paragraph", "heading", "listItem", "codeBlock",
            "blockquote", "tableRow", "rule", "hardBreak");

    public static String plainText(JsonElement value) {
        var result = new StringBuilder();
        appendText(value, result, true);
        return result.toString().strip();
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
        var attrs = node.getAsJsonObject("attrs");
        JiraAdfInline.append(node, type, attrs, result);
        var children = node.getAsJsonArray("content");
        if (children != null && "orderedList".equals(type)) {
            int number = attrs != null && attrs.has("order") ? attrs.get("order").getAsInt() : 1;
            for (var child : children) {
                result.append(number++).append(". ");
                appendText(child, result, false);
            }
        } else if (children != null) {
            children.forEach(child -> appendText(child, result, true));
        }
        if (BLOCKS.contains(type) && ("hardBreak".equals(type) || result.isEmpty() || result.charAt(result.length() - 1) != '\n')) {
            result.append('\n');
        }
        if ("tableCell".equals(type) || "tableHeader".equals(type)) result.append('\t');
    }
}
