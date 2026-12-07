package com.maslonka.jiraworklog.infrastructure;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraEstimateRequests {
    private final JiraTransport transport;

    JiraEstimateRequests(JiraTransport transport) { this.transport = transport; }

    private static final String TIME_TRACKING_FIELD = "timetracking";

    public boolean canEditEstimates(String key) throws IOException, InterruptedException {
        var fields = transport.readObject(issueResource(key) + "/editmeta").getAsJsonObject(FIELDS_FIELD);
        return fields != null && fields.has(TIME_TRACKING_FIELD) && !fields.get(TIME_TRACKING_FIELD).isJsonNull();
    }

    public void updateEstimates(String key, String original, String remaining) throws IOException, InterruptedException {
        var changes = new java.util.LinkedHashMap<String, String>();
        if (original != null) changes.put("originalEstimate", original);
        if (remaining != null) changes.put("remainingEstimate", remaining);
        if (changes.isEmpty()) return;
        transport.request("PUT", issueResource(key),
                GSON.toJson(Map.of("update", Map.of(TIME_TRACKING_FIELD, List.of(Map.of("edit", changes))))));
    }
}
