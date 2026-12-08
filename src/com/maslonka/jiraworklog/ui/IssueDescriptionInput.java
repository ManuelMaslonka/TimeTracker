package com.maslonka.jiraworklog.ui;

import com.google.gson.*;

import java.util.ArrayList;
import java.util.List;

record IssueDescriptionInput(String text, List<IssueDescriptionBlock> blocks) {
    static IssueDescriptionInput from(JsonElement original) {
        if (original.isJsonNull()) return new IssueDescriptionInput("", List.of());
        if (original instanceof JsonPrimitive primitive) return new IssueDescriptionInput(primitive.getAsString(), List.of());
        if (!(original instanceof JsonObject doc) || !(doc.get("content") instanceof JsonArray content)) {
            throw new IllegalArgumentException("Expected a Jira description document");
        }
        var blocks = new ArrayList<IssueDescriptionBlock>();
        for (var node : content) blocks.add(IssueDescriptionBlock.from(node, blocks.size() + 1));
        return new IssueDescriptionInput(String.join("\n", blocks.stream().map(IssueDescriptionBlock::text).toList()),
                List.copyOf(blocks));
    }

    JsonElement parse(String edited) {
        var content = IssueDescriptionMerge.merge(edited, blocks);
        if (edited.isBlank()) return JsonNull.INSTANCE;
        var doc = new JsonObject();
        doc.addProperty("type", "doc");
        doc.addProperty("version", 1);
        doc.add("content", content);
        return doc;
    }
}
