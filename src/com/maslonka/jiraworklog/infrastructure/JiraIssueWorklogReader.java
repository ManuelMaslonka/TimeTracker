package com.maslonka.jiraworklog.infrastructure;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraIssueWorklogReader {
    private final JiraTransport transport;

    JiraIssueWorklogReader(JiraTransport transport) { this.transport = transport; }

    List<IssueWorklog> issueWorklogs(String key) throws IOException, InterruptedException {
        String account;
        try {
            account = currentAccount();
        } catch (IOException | RuntimeException _) {
            account = "";
        }
        var times = new ArrayList<IssueWorklog>();
        var seen = new HashSet<String>();
        int start = 0;
        while (true) {
            var page = transport.readObject(issuePath(key) + "?maxResults=100&startAt=" + start);
            var worklogs = page.getAsJsonArray("worklogs");
            if (page.has("startAt") && page.get("startAt").getAsInt() != start) {
                throw new IOException("Unexpected Jira worklog page");
            }
            for (var item : worklogs) {
                var log = item.getAsJsonObject();
                String id = log.get("id").getAsString();
                if (!seen.add(id)) continue;
                times.add(JiraIssueWorklogRow.read(log, id, account));
            }
            start += worklogs.size();
            if (start >= page.get("total").getAsInt()) {
                times.sort(java.util.Comparator.comparing((IssueWorklog entry) -> entry.started().toInstant()).reversed());
                return List.copyOf(times);
            }
            if (worklogs.isEmpty()) throw new IOException("Incomplete Jira worklog page");
        }
    }

    String currentAccount() throws IOException, InterruptedException {
        return JiraIssueFields.value(transport.readObject("/myself"), ACCOUNT_ID_FIELD);
    }
}
