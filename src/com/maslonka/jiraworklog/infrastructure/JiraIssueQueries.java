package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogReport;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraIssueQueries {
    private final JiraTransport transport;

    JiraIssueQueries(JiraTransport transport) { this.transport = transport; }

    public IssueDetails issueDetails(String key) throws IOException, InterruptedException {
        return JiraIssueDetails.read(transport, issueResource(key));
    }

    public void watch(String key, boolean watching) throws IOException, InterruptedException {
        JiraWatchRequests.set(transport, key, watching);
    }

    public byte[] imagePreview(JiraImageAttachment image, int width, int height) throws IOException, InterruptedException {
        return transport.thumbnail(image.id(), width, height);
    }

    public byte[] imageContent(JiraImageAttachment image) throws IOException, InterruptedException {
        return transport.attachmentContent(image.id());
    }

    public List<IssueReference> epicChildren(String key) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        String jql = "parent = \"" + key + "\" ORDER BY key ASC";
        var children = new java.util.LinkedHashMap<String, IssueReference>();
        var tokens = new HashSet<String>();
        String token = null;
        do {
            var page = new JiraDashboardQueries(transport).dashboardIssues(jql, token);
            for (var child : page.issues()) {
                children.putIfAbsent(child.key(), new IssueReference(child.key(), child.summary(), child.status()));
            }
            token = page.nextToken();
            if (token != null && !tokens.add(token)) throw new IOException("Unexpected Jira issue page");
        } while (token != null);
        return List.copyOf(children.values());
    }
}
