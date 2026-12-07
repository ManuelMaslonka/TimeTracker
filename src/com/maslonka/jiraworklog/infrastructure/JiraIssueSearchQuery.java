package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssueSearchQuery {
    private JiraIssueSearchQuery() {}

    static String from(String query) {
        String text = query.strip().replaceAll("\\p{Cntrl}", " ");
        if (text.length() > 120) {
            throw new IllegalArgumentException(text("enter.an.issue.key.or.summary.up.to.120.characters"));
        }
        String upper = text.toUpperCase(java.util.Locale.ROOT);
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
        if (text.isBlank()) {
            return "assignee = currentUser() ORDER BY updated DESC, key ASC";
        } else if (upper.matches("[A-Z][A-Z0-9_]*-[1-9]\\d*")) {
            return "key = \"" + upper + "\"";
        } else {
            return "text ~ \"" + escaped + "\" ORDER BY updated DESC";
        }

    }
}
