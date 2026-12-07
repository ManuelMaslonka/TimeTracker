package com.maslonka.jiraworklog.infrastructure;


import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

public class JiraTransitionRequestTest {
    @Test
    public void readsTransitionsAndSubmitsTheSelectedTransitionId() throws Exception {
        var requests = new ArrayList<String>();
        var jira = new JiraWorklogs((method, path, body) -> {
            requests.add(method + " " + path);
            if ("GET".equals(method)) {
                return json("""
                        {"transitions":[
                          {"id":"31","name":"Start work","to":{"name":"In Progress"},"fields":{}},
                          {"id":"42","name":"Resolve","to":{"name":"Done"},
                           "fields":{"resolution":{"required":true,"hasDefaultValue":false}}}
                        ]}
                        """);
            }
            assertEquals("31", json(body).getAsJsonObject("transition").get("id").getAsString());
            return null;
        });
        var transitions = jira.transitions().issueTransitions("DEMO-1");
        assertEquals("In Progress", transitions.getFirst().targetStatus());
        assertFalse(transitions.getFirst().needsInput());
        assertTrue(transitions.getLast().needsInput());
        jira.transitions().transitionIssue("DEMO-1", transitions.getFirst());
        assertEquals(java.util.List.of("GET /issue/DEMO-1/transitions?expand=transitions.fields",
                "POST /issue/DEMO-1/transitions"), requests);
    }
}
