package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssuePage;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

final class JiraNumberSearch {
    private JiraNumberSearch() {}

    static boolean isNumber(String input) { return input.matches("[1-9][0-9]{0,18}"); }

    static IssuePage read(String jql, String number, PageReader reader) throws IOException, InterruptedException {
        var matches = new LinkedHashMap<String, DashboardIssue>();
        var tokens = new HashSet<String>();
        String token = null;
        do {
            var page = reader.read(jql, token);
            for (var issue : page.issues()) {
                if (issue.key().endsWith("-" + number)) matches.putIfAbsent(issue.key(), issue);
            }
            token = page.nextToken();
            if (token != null && !tokens.add(token)) throw new IOException("Repeated Jira search page");
        } while (token != null);
        return new IssuePage(List.copyOf(matches.values()), null);
    }

    interface PageReader {
        IssuePage read(String jql, String token) throws IOException, InterruptedException;
    }
}
