package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import com.maslonka.jiraworklog.domain.WorklogReport;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JiraSprintRequests {
    static final String AGILE = "/rest/agile/1.0/";
    private final JiraTransport transport;

    JiraSprintRequests(JiraTransport transport) { this.transport = transport; }

    public JiraSprintAssignment current(String key) throws IOException, InterruptedException {
        var response = transport.readObject(AGILE + JiraPaths.issueResource(key).substring(1) + "?fields=sprint");
        var fields = response.getAsJsonObject("fields");
        return fields.get("sprint") instanceof JsonObject sprint
                ? new JiraSprintAssignment(sprint.get("id").getAsLong(), JiraIssueFields.value(sprint, "name"))
                : new JiraSprintAssignment(null, "");
    }

    public List<JiraSprintChoice> choices(String key) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        var project = key.substring(0, key.lastIndexOf('-'));
        var boards = JiraSprintPages.read(transport, "board?type=scrum&projectKeyOrId=" + JiraPaths.encode(project));
        var sprints = new LinkedHashMap<Long, JiraSprintChoice>();
        for (var board : boards) {
            var path = "board/" + board.get("id").getAsLong() + "/sprint?state=active,future";
            for (var sprint : JiraSprintPages.read(transport, path)) {
                long id = sprint.get("id").getAsLong();
                var choice = new JiraSprintChoice(id, JiraIssueFields.value(sprint, "name"),
                        JiraIssueFields.value(board, "name"), JiraIssueFields.value(sprint, "state"));
                sprints.putIfAbsent(id, choice);
                if (board.get("id").equals(sprint.get("originBoardId"))) sprints.put(id, choice);
            }
        }
        return List.copyOf(sprints.values());
    }

    public void move(String key, JiraSprintChoice sprint) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        var path = sprint == null ? "backlog/issue" : "sprint/" + sprint.id() + "/issue";
        transport.request("POST", AGILE + path, JiraResponse.GSON.toJson(Map.of("issues", List.of(key))));
    }
}
