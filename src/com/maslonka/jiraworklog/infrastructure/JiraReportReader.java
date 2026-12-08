package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraReportReader {
    private final JiraTransport transport;

    JiraReportReader(JiraTransport transport) { this.transport = transport; }

    WorklogReport read(WorklogPeriod period) throws IOException, InterruptedException {
        LocalDate first = period.start();
        LocalDate end = period.end();
        String account = transport.readObject("/myself").get(ACCOUNT_ID_FIELD).getAsString();
        String jql = "worklogAuthor = currentUser() AND worklogDate >= \"" + first.minusDays(1)
                + "\" AND worklogDate < \"" + end.plusDays(1) + "\" ORDER BY key ASC";
        List<WorklogReport.Issue> rows = new ArrayList<>();
        Set<String> issues = new HashSet<>();
        readReportPages(jql, account, first, end, rows, issues);
        return new WorklogReport(rows);
    }

    private void readReportPages(String jql, String account, LocalDate first, LocalDate end,
                                 List<WorklogReport.Issue> rows, Set<String> issues)
            throws IOException, InterruptedException {
        Set<String> pages = new HashSet<>();
        String token = null;
        do {
            var page = transport.readObject(searchPath(jql, 50, token, "summary,issuetype"));
            JiraReportIssues.add(transport, page.getAsJsonArray(ISSUES_FIELD), account, first, end, rows, issues);
            token = nextPageToken(page);
            if (token != null && !pages.add(token)) {
                throw new IOException(text("jira.returned.the.same.page.of.results.twice"));
            }
        } while (token != null && !token.isEmpty());
    }
}
