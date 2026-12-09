package com.maslonka.jiraworklog.infrastructure;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;
import static org.junit.Assert.*;

public class JiraSprintRequestsTest {
    @Test
    public void readsCurrentAndEligibleSprintsAndMovesById() throws Exception {
        var writes = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            if ("POST".equals(method)) {
                assertEquals(json("{\"issues\":[\"DEMO-123\"]}"), json(body));
                writes.add(path);
                return null;
            }
            if (path.equals("/rest/agile/1.0/issue/DEMO-123?fields=sprint")) {
                return json("{\"fields\":{\"sprint\":{\"id\":41,\"name\":\"Current sprint\"}}}");
            }
            if (path.startsWith("/rest/agile/1.0/board?type=scrum&projectKeyOrId=DEMO&")) {
                return json("{\"isLast\":true,\"values\":[{\"id\":12,\"name\":\"Team board\"}]}");
            }
            assertTrue(path.startsWith("/rest/agile/1.0/board/12/sprint?state=active,future&"));
            return json("{\"isLast\":true,\"values\":[{\"id\":42,\"name\":\"Next sprint\",\"state\":\"future\"}]}");
        });
        var api = jira.sprints();
        assertEquals(new JiraSprintAssignment(41L, "Current sprint"), api.current("DEMO-123"));
        var next = api.choices("DEMO-123").getFirst();
        assertEquals(new JiraSprintChoice(42, "Next sprint", "Team board", "future"), next);
        api.move("DEMO-123", next);
        api.move("DEMO-123", null);
        assertEquals(List.of("/rest/agile/1.0/sprint/42/issue", "/rest/agile/1.0/backlog/issue"), writes);
    }
}
