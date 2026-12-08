package com.maslonka.jiraworklog.ui;

import com.google.gson.JsonArray;

import java.util.List;

final class IssueDescriptionMerge {
    private IssueDescriptionMerge() {}

    static JsonArray merge(String edited, List<IssueDescriptionBlock> blocks) {
        var result = new JsonArray();
        String lines = "\n" + edited.replace("\r\n", "\n").replace('\r', '\n') + "\n";
        int cursor = 0;
        for (var block : blocks) {
            int start = lines.indexOf("\n" + block.text() + "\n", cursor);
            if (start < 0 && block.protectedBlock()) throw new IllegalArgumentException("Protected block missing");
            if (start < 0) continue;
            appendParagraphs(result, lines, cursor, start);
            result.add(block.node().deepCopy());
            cursor = start + block.text().length() + 1;
        }
        appendParagraphs(result, lines, cursor, lines.length() - 1);
        return result;
    }

    private static void appendParagraphs(JsonArray result, String lines, int from, int to) {
        if (to <= from) return;
        for (String line : lines.substring(from + 1, to).split("\n", -1)) {
            result.add(IssueDescriptionStyle.block(line));
        }
    }
}
