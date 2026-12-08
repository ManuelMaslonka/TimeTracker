package com.maslonka.jiraworklog.ui;

import com.google.gson.*;
import com.maslonka.jiraworklog.infrastructure.JiraAdf;

import com.maslonka.jiraworklog.i18n.Texts;

record IssueDescriptionBlock(String text, JsonElement node, boolean protectedBlock) {
    static IssueDescriptionBlock from(JsonElement node, int position) {
        if (containsMedia(node) || "rule".equals(kind(node))) {
            return new IssueDescriptionBlock("[" + Texts.text("issue.description.preserved") + " " + position + "]", node, true);
        }
        if ("paragraph".equals(kind(node)) && node.getAsJsonObject().get("content") instanceof JsonArray content) {
            var value = new StringBuilder();
            boolean onlyText = true;
            for (var child : content) {
                if (!"text".equals(kind(child))) {
                    onlyText = false;
                    break;
                }
                value.append(child.getAsJsonObject().get("text").getAsString());
            }
            if (onlyText) return new IssueDescriptionBlock(value.toString(), node, false);
        }
        return new IssueDescriptionBlock(JiraAdf.plainText(node), node, false);
    }

    private static boolean containsMedia(JsonElement node) {
        if ("media".equals(kind(node)) || "mediaInline".equals(kind(node))) return true;
        if (!(node instanceof JsonObject block) || !(block.get("content") instanceof JsonArray children)) return false;
        for (var child : children) {
            if (containsMedia(child)) return true;
        }
        return false;
    }

    private static String kind(JsonElement node) {
        if (node instanceof JsonObject object && object.get("type") instanceof JsonPrimitive type) return type.getAsString();
        return "";
    }
}
