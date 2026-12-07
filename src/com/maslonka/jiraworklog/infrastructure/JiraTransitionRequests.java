package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.maslonka.jiraworklog.infrastructure.JiraIssueData.*;
import static com.maslonka.jiraworklog.infrastructure.JiraPaths.*;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.*;

public final class JiraTransitionRequests {
    private final JiraTransport transport;

    JiraTransitionRequests(JiraTransport transport) { this.transport = transport; }

    public List<IssueTransition> issueTransitions(String key) throws IOException, InterruptedException {
        var response = transport.readObject(transitionPath(key) + "?expand=transitions.fields");
        var transitions = new ArrayList<IssueTransition>();
        for (JsonElement element : response.getAsJsonArray("transitions")) {
            var transition = element.getAsJsonObject();
            var fields = transition.getAsJsonObject(FIELDS_FIELD);
            boolean needsInput = fields != null && fields.entrySet().stream().anyMatch(entry -> {
                var field = entry.getValue().getAsJsonObject();
                return flag(field, "required") && !flag(field, "hasDefaultValue");
            });
            transitions.add(new IssueTransition(transition.get("id").getAsString(),
                    transition.get("name").getAsString(), JiraResponse.fieldName(transition, "to"), needsInput));
        }
        return List.copyOf(transitions);
    }

    public void transitionIssue(String key, IssueTransition transition) throws IOException, InterruptedException {
        transport.request("POST", transitionPath(key), GSON.toJson(Map.of("transition", Map.of("id", transition.id()))));
    }
    private static String transitionPath(String key) {
        return issueResource(key) + "/transitions";
    }
}
