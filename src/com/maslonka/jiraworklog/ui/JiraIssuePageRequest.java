package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssuePage;

import java.io.IOException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuePageRequest {
    private JiraIssuePageRequest() {}

    static PageResult fetch(String site, String jql, String token, String input) {
        try {
            var jira = JiraConnection.connect(site);
            if (jira != null) {
                var dashboard = jira.dashboard();
                var page = JiraNumberSearch.isNumber(input)
                        ? JiraNumberSearch.read(jql, input, dashboard::dashboardIssues)
                        : dashboard.dashboardIssues(jql, token);
                return new PageResult(page, null);
            }
            return new PageResult(null, text("connect.to.jira.first"));
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException _) {
            // The dashboard displays a retryable load error.
        }
        return new PageResult(null, text("dashboard.error"));
    }

    record PageResult(IssuePage page, String error) {}
}
