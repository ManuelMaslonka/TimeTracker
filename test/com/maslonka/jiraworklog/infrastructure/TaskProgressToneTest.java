package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.TaskState;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertEquals;


public class TaskProgressToneTest {
    @Test
    public void reportsProgressAcrossTaskPhases() {
        assertSame(TaskState.ProgressTone.COMPLETE, new TaskState("JIRA-1", "review", null, java.util.List.of(
                new TaskState.Step(1, "Hotovo", "done"))).progressTone());
        assertSame(TaskState.ProgressTone.WAITING, new TaskState("JIRA-2", "plan", null, null).progressTone());
        var activeState = new TaskState("JIRA-3", "implement", null, java.util.List.of(
                new TaskState.Step(1, "Rozpracované", "in_progress"),
                new TaskState.Step(2, "Čaká", "pending")));
        assertSame(TaskState.ProgressTone.ACTIVE, activeState.progressTone());
        assertEquals("0/2", activeState.progress());
        assertEquals("1. Rozpracované", activeState.currentStep());
        var doneState = new TaskState("JIRA-4", "plan", null,
                java.util.List.of(new TaskState.Step(1, "Hotovo", "done")));
        assertSame(TaskState.ProgressTone.COMPLETE, doneState.progressTone());
        assertEquals("—", doneState.currentStep());
        var completedWithBlocked = new TaskState("JIRA-5", "done", null, java.util.List.of(
                new TaskState.Step(1, "Blokovaný", "blocked")));
        assertSame(TaskState.ProgressTone.BLOCKED, completedWithBlocked.progressTone());
        var waitingState = new TaskState("JIRA-6", "intake", null, java.util.List.of());
        assertSame(TaskState.ProgressTone.WAITING, waitingState.progressTone());
        var mutableSteps = new java.util.ArrayList<TaskState.Step>();
        mutableSteps.add(new TaskState.Step(1, "Krok", "done"));
        var immutableState = new TaskState("JIRA-7", "review", null, mutableSteps);
        mutableSteps.clear();
        assertEquals("1/1", immutableState.progress());
    }

    @Test
    public void copiesStepsAndPrioritizesBlockedState() {
        var steps = new java.util.ArrayList<TaskState.Step>();
        steps.add(new TaskState.Step(1, "Blokovaný", "blocked"));
        var state = new TaskState("DEMO-100", "done", null, steps);
        steps.clear();
        assertEquals(1, state.steps().size());
        assertSame(TaskState.ProgressTone.BLOCKED, state.progressTone());
    }
}
