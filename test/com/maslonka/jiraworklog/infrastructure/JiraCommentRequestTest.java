package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JiraCommentRequestTest {
    @Test
    public void postsPlainCommentAsAdfWithoutLosingBlankLines() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> {
            assertEquals("POST", method);
            assertEquals("/issue/DEMO-1/comment", path);
            var document = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("body");
            assertEquals("doc", document.get("type").getAsString());
            assertEquals(1, document.get("version").getAsInt());
            var lines = document.getAsJsonArray("content");
            assertEquals(3, lines.size());
            assertTrue(lines.get(1).getAsJsonObject().getAsJsonArray("content").isEmpty());
            assertEquals("Next", lines.get(2).getAsJsonObject().getAsJsonArray("content").get(0)
                    .getAsJsonObject().get("text").getAsString());
            return null;
        });
        jira.comments().addComment("DEMO-1", "First\n\nNext");
    }
}
