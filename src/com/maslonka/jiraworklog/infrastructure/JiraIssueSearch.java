package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraIssueSearch {
    private final JiraTransport transport;

    JiraIssueSearch(JiraTransport transport) { this.transport = transport; }

    List<IssueMatch> find(String query) throws IOException, InterruptedException {
        String filter = JiraIssueSearchQuery.from(query);
        var matches = new java.util.LinkedHashMap<String, IssueMatch>();
        Set<String> pages = new HashSet<>();
        String token = null;
        do {
            String path = searchPath(filter, 30, token);
            var page = transport.readObject(path);
            for (JsonElement element : page.getAsJsonArray(ISSUES_FIELD)) {
                var issue = element.getAsJsonObject();
                String key = issue.get("key").getAsString();
                matches.putIfAbsent(key, new IssueMatch(key, issue.getAsJsonObject(FIELDS_FIELD).get(SUMMARY_FIELD).getAsString()));
            }
            token = nextPageToken(page);
            if (token != null && !pages.add(token)) {
                throw new IOException(text("jira.returned.the.same.page.of.results.twice"));
            }
        } while (token != null && !token.isEmpty());
        return List.copyOf(matches.values());
    }
}
