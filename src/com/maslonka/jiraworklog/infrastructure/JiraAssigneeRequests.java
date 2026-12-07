package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogReport;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraAssigneeRequests {
    private final JiraTransport transport;

    JiraAssigneeRequests(JiraTransport transport) { this.transport = transport; }

    public List<AssignableUser> assignableUsers(String key, String query) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        var users = transport.request("GET", "/user/assignable/search?issueKey=" + encode(key)
                + "&maxResults=50&query=" + encode(query), null).getAsJsonArray();
        var result = new ArrayList<AssignableUser>();
        for (var entry : users) {
            var user = entry.getAsJsonObject();
            String id = JiraIssueFields.value(user, ACCOUNT_ID_FIELD);
            if (!id.isBlank() && flag(user, "active")) {
                result.add(new AssignableUser(id, JiraIssueFields.value(user, DISPLAY_NAME_FIELD),
                        JiraIssueFields.value(user, "emailAddress")));
            }
        }
        return List.copyOf(result);
    }

    public void assignIssue(String key, AssignableUser user) throws IOException, InterruptedException {
        transport.request("PUT", issueResource(key) + "/assignee", GSON.toJson(Map.of(ACCOUNT_ID_FIELD, user.accountId())));
    }
}
