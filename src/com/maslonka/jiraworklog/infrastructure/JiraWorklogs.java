package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.io.IOException;
import java.util.List;

public final class JiraWorklogs implements WorklogGateway {
    private final JiraTransport transport;
    private final JiraWorklogChanges changes;

    JiraWorklogs(JiraTransport transport) {
        this.transport = transport;
        changes = new JiraWorklogChanges(transport);
    }

    public static String site(String value) { return JiraSite.site(value); }
    public static JiraWorklogs connect(String url, String email, String token) {
        return new JiraWorklogs(JiraHttpTransport.connect(url, email, token));
    }

    public JiraIssueQueries issues() { return new JiraIssueQueries(transport); }
    public JiraDashboardQueries dashboard() { return new JiraDashboardQueries(transport); }
    public JiraIssueTimes issueTimes() { return new JiraIssueTimes(transport); }
    public JiraCommentRequests comments() { return new JiraCommentRequests(transport); }
    public JiraAssigneeRequests assignees() { return new JiraAssigneeRequests(transport); }
    public JiraTransitionRequests transitions() { return new JiraTransitionRequests(transport); }
    public JiraDescriptionRequests descriptions() { return new JiraDescriptionRequests(transport); }
    public JiraSprintRequests sprints() { return new JiraSprintRequests(transport); }
    public JiraEstimateRequests estimates() { return new JiraEstimateRequests(transport); }

    @Override public WorklogReport report(WorklogPeriod period) throws IOException, InterruptedException {
        return new JiraReportReader(transport).read(period);
    }
    @Override public List<IssueMatch> findIssues(String query) throws IOException, InterruptedException {
        return new JiraIssueSearch(transport).find(query);
    }
    @Override public void add(String key, WorklogInterval interval) throws IOException, InterruptedException {
        changes.add(key, interval);
    }
    @Override public void update(String key, WorklogEntry entry, WorklogInterval interval) throws IOException, InterruptedException {
        changes.update(key, entry, interval);
    }
    @Override public void delete(String key, WorklogEntry entry) throws IOException, InterruptedException {
        changes.delete(key, entry);
    }
}
