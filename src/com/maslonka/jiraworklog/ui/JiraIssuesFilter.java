package com.maslonka.jiraworklog.ui;

import java.util.Locale;

import static com.maslonka.jiraworklog.i18n.Texts.text;

enum JiraIssuesFilter {
    ACTIVE("dashboard.active", "assignee = currentUser() AND sprint in openSprints()"),
    FUTURE("dashboard.future", "assignee = currentUser() AND sprint in futureSprints()"),
    WATCHED("dashboard.watched", "watcher = currentUser()"),
    PROJECT("dashboard.project", "assignee = currentUser()");

    private final String label;
    private final String query;

    JiraIssuesFilter(String label, String query) {
        this.label = label;
        this.query = query;
    }

    @Override public String toString() { return text(label); }

    String jql(String input) {
        String condition = query;
        if (this == PROJECT && !input.isBlank()) {
            String key = input.strip().toUpperCase(Locale.ROOT);
            if (!key.matches("[A-Z][A-Z0-9_]{0,49}")) {
                throw new IllegalArgumentException(text("dashboard.project.invalid"));
            }
            condition = "project = \"" + key + "\"";
        }
        return condition + " ORDER BY updated DESC, key ASC";
    }
}
