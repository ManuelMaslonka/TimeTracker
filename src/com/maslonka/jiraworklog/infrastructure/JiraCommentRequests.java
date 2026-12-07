package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraCommentRequests {
    private final JiraTransport transport;

    JiraCommentRequests(JiraTransport transport) { this.transport = transport; }

    public void addComment(String key, String body) throws IOException, InterruptedException {
        if (body.isBlank()) throw new IllegalArgumentException("The comment must not be blank.");
        var paragraphs = body.split("\\R", -1);
        var content = new ArrayList<Map<String, Object>>();
        for (String line : paragraphs) {
            content.add(Map.of("type", "paragraph", "content", line.isEmpty() ? List.of()
                    : List.of(Map.of("type", "text", "text", line))));
        }
        transport.request("POST", issueResource(key) + "/comment",
                GSON.toJson(Map.of("body", Map.of("type", "doc", "version", 1, "content", content))));
    }
}
