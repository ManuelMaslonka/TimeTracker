package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;

import java.util.stream.Collectors;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueClipboardText {
    private IssueClipboardText() {}

    static String commitText(IssueDetails issue) { return issue.key() + " - " + issue.summary(); }

    static String copyText(IssueDetails issue) {
        return issue.key() + " · " + issue.summary() + "\n\n" + issueText(issue)
                + "\n\n" + text("issue.detail.comments") + "\n"
                + (issue.comments().isEmpty() ? text("issue.detail.no.comments") : commentText(issue));
    }

    private static String issueText(IssueDetails issue) {
        return issueFields(issue) + "\n" + text("issue.detail.description") + "\n\n"
                + (issue.description().isBlank() ? text("issue.detail.no.description") : issue.description());
    }

    static String issueFields(IssueDetails issue) {
        return field("status", issue.status()) + field("issue.detail.assignee", issue.assignee())
                + field("dashboard.type", issue.type()) + field("dashboard.priority", issue.priority())
                + field("issue.detail.severity", issue.severity()) + field("issue.detail.reporter", issue.reporter())
                + field("issue.detail.created", issue.created()) + field("issue.detail.labels", issue.labels())
                + field("issue.detail.components", issue.components()) + field("issue.detail.fix.versions", issue.fixVersions());
    }

    private static String field(String key, String value) {
        return value.isBlank() ? "" : text(key) + ": " + value + "\n";
    }

    private static String commentText(IssueDetails issue) {
        return issue.comments().stream().map(comment -> comment.author() + " · " + comment.created() + "\n" + comment.body())
                .collect(Collectors.joining("\n\n"));
    }

}
