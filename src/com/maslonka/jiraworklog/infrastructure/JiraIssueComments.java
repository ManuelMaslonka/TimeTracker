package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueComment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;

final class JiraIssueComments {
    private JiraIssueComments() {}

    static List<IssueComment> read(JiraTransport transport, String path)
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
                        JiraAdf.plainText(comment.get("body"))));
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
}
