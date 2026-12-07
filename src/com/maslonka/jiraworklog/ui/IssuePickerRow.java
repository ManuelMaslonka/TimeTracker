package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

record IssuePickerRow(String group, IssueMatch issue) {
    @Override public @org.jetbrains.annotations.NotNull String toString() {
        if (issue == null) return group;
        return issue.summary().isBlank() ? issue.key() : issue.toString();
    }
}
