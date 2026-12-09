package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;

import java.io.IOException;
import java.util.List;

final class IssueDetailLoader {
    private IssueDetailLoader() {}

    static LoadedIssue fetch(String site, String key) throws IOException, InterruptedException {
        var jira = JiraConnection.connect(site);
        if (jira == null) throw new IllegalStateException();
        var details = jira.issues().issueDetails(key);
        List<IssueWorklog> entries = null;
        List<IssueReference> children = List.of();
        try {
            entries = jira.issueTimes().issueWorklogs(key);
        } catch (IOException | RuntimeException _) {
            // Worklogs can be unavailable while the issue is readable.
        }
        if (details.connections().epic()) {
            try {
                children = jira.issues().epicChildren(details.key());
            } catch (IOException | RuntimeException _) {
                children = null;
            }
        }
        JiraSprintAssignment sprint = null;
        try {
            sprint = jira.sprints().current(key);
        } catch (IOException | RuntimeException _) {
            // Sprint data can be unavailable on projects without Jira Software.
        }
        return new LoadedIssue(details, entries, children, sprint);
    }

    record LoadedIssue(IssueDetails issue, List<IssueWorklog> entries, List<IssueReference> children, JiraSprintAssignment sprint) {}
}
