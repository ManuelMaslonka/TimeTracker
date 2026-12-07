package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogInterval;
import java.io.IOException;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraIssueTimes {
    private final JiraIssueWorklogReader reader;
    private final JiraWorklogChanges changes;

    JiraIssueTimes(JiraTransport transport) {
        reader = new JiraIssueWorklogReader(transport);
        changes = new JiraWorklogChanges(transport);
    }

    public List<IssueWorklog> issueWorklogs(String key) throws IOException, InterruptedException {
        return reader.issueWorklogs(key);
    }

    private void checkOwner(IssueWorklog log) throws IOException, InterruptedException {
        if (!log.own() || log.authorId().isBlank() || !log.authorId().equals(reader.currentAccount())) {
            throw new IOException("Worklog owner does not match the current Jira account");
        }
    }

    public void editOwnWorklog(String key, IssueWorklog log, WorklogInterval interval)
            throws IOException, InterruptedException {
        checkOwner(log);
        changes.update(key, log.entry(), interval);
    }

    public void deleteOwnWorklog(String key, IssueWorklog log) throws IOException, InterruptedException {
        checkOwner(log);
        changes.delete(key, log.entry());
    }
}
