package com.maslonka.jiraworklog.ui;

import java.util.Locale;

import static com.maslonka.jiraworklog.i18n.Texts.text;

enum JiraIssuesFilter {
    ACTIVE("dashboard.active", "assignee = currentUser() AND sprint in openSprints() AND statusCategory != Done"),
    FUTURE("dashboard.future", "assignee = currentUser() AND sprint in futureSprints() AND statusCategory != Done"),
    WATCHED("dashboard.watched", "watcher = currentUser()"),
    PROJECT("dashboard.project", "updated >= -30d");

    private final String label;
    private final String query;

    JiraIssuesFilter(String label, String query) {
        this.label = label;
        this.query = query;
    }

    @Override public String toString() { return text(label); }

    String jql(String input) { return jql(input, false); }

    String jql(String input, boolean mine) {
        String condition = query;
        if (this == PROJECT && !input.isBlank()) {
            String key = input.strip().toUpperCase(Locale.ROOT);
            if (JiraNumberSearch.isNumber(key)) return "issuekey ~ \"-" + key + "\" ORDER BY key ASC";
            com.maslonka.jiraworklog.domain.WorklogReport.validateIssueKey(key);
            return "key = \"" + key + "\"";
        }
        if (this == PROJECT && mine) condition += " AND assignee = currentUser()";
        return condition + " ORDER BY updated DESC, key ASC";
    }
}
