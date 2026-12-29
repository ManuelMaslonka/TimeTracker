package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import java.time.OffsetDateTime;
import java.util.List;

public final class JiraIssueData {
    private JiraIssueData() {}

    public record IssueReference(String key, String summary, String status) {}

    public record IssueLink(String relationship, IssueReference issue) {}

    public record IssueConnections(IssueReference parent, boolean parentIsEpic, boolean epic,
                                   List<IssueLink> links, List<IssueReference> subtasks) {}

    public record IssueWorklog(String id, String author, String authorId, OffsetDateTime started, long seconds, boolean own) {
        public WorklogEntry entry() {
            return new WorklogEntry(id, started, new WorklogDuration(seconds));
        }
    }

    public record AssignableUser(String accountId, String name, String email) {
        @Override public @org.jetbrains.annotations.NotNull String toString() { return email.isBlank() ? name : name + " · " + email; }
    }

    public record IssueDetails(String key, String summary, String description, String type, String priority,
                               String status, String statusCategory, String assignee, String severity, String reporter, String created,
                               String labels, String components, String fixVersions, List<IssueComment> comments, Long originalSeconds, Long remainingSeconds, IssueConnections connections, Long loggedSeconds, List<JiraImageAttachment> images, Boolean watching) {}

    public record IssueComment(String author, String created, String body) {}

    public record IssueTransition(String id, String action, String targetStatus, boolean needsInput) {
        @Override public @org.jetbrains.annotations.NotNull String toString() { return action + " → " + targetStatus; }
    }

    public record DashboardIssue(String key, String summary, String type, String priority, String status,
                                 Long remainingSeconds, String assignee, String statusCategory) {
        public DashboardIssue(String key, String summary, String type, String priority, String status, Long remainingSeconds) {
            this(key, summary, type, priority, status, remainingSeconds, "");
        }

        public DashboardIssue(String key, String summary, String type, String priority, String status, Long remainingSeconds, String assignee) {
            this(key, summary, type, priority, status, remainingSeconds, assignee, "");
        }

        public String projectKey() { return key.substring(0, key.lastIndexOf('-')); }
    }

    public record IssuePage(List<DashboardIssue> issues, String nextToken) {}
}
