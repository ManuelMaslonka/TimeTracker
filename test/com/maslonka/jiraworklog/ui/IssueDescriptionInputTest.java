package com.maslonka.jiraworklog.ui;

import com.google.gson.JsonNull;
import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.*;

public class IssueDescriptionInputTest {
    @Test
    public void preservesMediaWhenEditingFormattedDescription() {
        var original = JsonParser.parseString("""
                {"type":"doc","version":1,"content":[
                  {"type":"paragraph","content":[{"type":"text","text":"old"}]},
                  {"type":"mediaSingle","content":[{"type":"media","attrs":{"id":"example","type":"file"}}]}
                ]}
                """);
        var input = IssueDescriptionInput.from(original);
        assertTrue(input.text().startsWith("old\n"));
        var changed = input.parse(input.text().replace("old", "updated"));
        assertEquals(original.getAsJsonObject().getAsJsonArray("content").get(1),
                changed.getAsJsonObject().getAsJsonArray("content").get(1));
    }

    @Test
    public void preservesBlankLinesInPlainText() {
        var input = IssueDescriptionInput.from(JsonNull.INSTANCE);
        assertEquals("one\n\ntwo\n", IssueDescriptionInput.from(input.parse("one\n\ntwo\n")).text());
    }

    @Test
    public void savesEditorStylesAsJiraFormatting() {
        var document = IssueDescriptionInput.from(JsonNull.INSTANCE)
                .parse("# Heading\n> Quote\n**Bold** *Italic* `Code`");
        var blocks = document.getAsJsonObject().getAsJsonArray("content");
        assertEquals("heading", blocks.get(0).getAsJsonObject().get("type").getAsString());
        assertEquals("blockquote", blocks.get(1).getAsJsonObject().get("type").getAsString());
        var inline = blocks.get(2).getAsJsonObject().getAsJsonArray("content");
        assertEquals("strong", markAt(inline, 0));
        assertEquals("em", markAt(inline, 2));
        assertEquals("code", markAt(inline, 4));
    }

    private static String markAt(com.google.gson.JsonArray inline, int index) {
        return inline.get(index).getAsJsonObject().getAsJsonArray("marks").get(0)
                .getAsJsonObject().get("type").getAsString();
    }
}
