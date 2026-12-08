package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

record IssueDetailLocation(String site, DashboardIssue issue, int caret) {
    boolean disconnected() { return !java.util.Objects.equals(site, JiraConnection.configuredSite()); }
}
