package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.google.gson.JsonArray;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

final class JiraReportEntries {
    private final JiraTransport transport;

    JiraReportEntries(JiraTransport transport) { this.transport = transport; }

    List<WorklogEntry> read(String key, String account, LocalDate first, LocalDate end)
            throws IOException, InterruptedException {
        List<WorklogEntry> entries = new ArrayList<>();
        int start = 0;
        int total;
        long after = first.atStartOfDay(WorklogPeriod.ZONE).toInstant().toEpochMilli();
        long before = end.atStartOfDay(WorklogPeriod.ZONE).toInstant().toEpochMilli();
        boolean hasMore;
        do {
            var page = transport.readObject(issuePath(key) + "?maxResults=100&startAt=" + start
                    + "&startedAfter=" + (after - 1) + "&startedBefore=" + before);
            JsonArray worklogs = page.getAsJsonArray("worklogs");
            JiraReportEntryFilter.add(worklogs, account, first, end, entries);
            start += worklogs.size();
            total = page.get("total").getAsInt();
            hasMore = !worklogs.isEmpty() && start < total;
        } while (hasMore);
        return List.copyOf(entries);
    }
}
