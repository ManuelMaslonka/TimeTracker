package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraSprintChoice;
import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;
import org.junit.Test;
import java.util.List;

import static org.junit.Assert.*;

public class IssueSprintPickerTest {
    @Test
    public void searchesSprintAndBoardWithoutCaseSensitivity() {
        var current = new JiraSprintChoice(1, "Sprint 26", "Team Alpha", "active");
        var next = new JiraSprintChoice(2, "Sprint 27", "Team Beta", "future");
        var choices = List.of(current, next);
        assertArrayEquals(new Object[]{current}, IssueSprintPicker.matches(choices, " sprint 26 "));
        assertArrayEquals(new Object[]{next}, IssueSprintPicker.matches(choices, "BETA"));
        assertArrayEquals(new Object[]{"Backlog"}, IssueSprintPicker.matches(choices, "backlog"));
        assertArrayEquals(new Object[0], IssueSprintPicker.matches(choices, "absent"));
    }

    @Test
    public void marksAndSelectsCurrentSprintByIdAcrossDuplicateNames() {
        var other = new JiraSprintChoice(1, "Sprint 26", "Team Alpha", "active");
        var current = new JiraSprintChoice(2, "Sprint 26", "Team Beta", "active");
        var assignment = new JiraSprintAssignment(2L, "Sprint 26");
        var list = new javax.swing.JList<>(new JiraSprintChoice[]{other, current});
        SprintChoiceRenderer.preselect(list, assignment);
        assertEquals(current, list.getSelectedValue());
        assertFalse(SprintChoiceRenderer.isCurrent(other, assignment));
        assertTrue(SprintChoiceRenderer.isCurrent(current, assignment));
    }
}
