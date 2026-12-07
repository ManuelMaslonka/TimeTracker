package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.TaskState;
import org.junit.Test;

public class TaskProgressToneTest {
    @Test
    public void reportsProgressAcrossTaskPhases() {
        assert new TaskState("JIRA-1", "review", null, java.util.List.of(
                new TaskState.Step(1, "Hotovo", "done"))).progressTone() == TaskState.ProgressTone.COMPLETE;
        assert new TaskState("JIRA-2", "plan", null, null).progressTone() == TaskState.ProgressTone.WAITING;
        var activeState = new TaskState("JIRA-3", "implement", null, java.util.List.of(
                new TaskState.Step(1, "Rozpracované", "in_progress"),
                new TaskState.Step(2, "Čaká", "pending")));
        assert activeState.progressTone() == TaskState.ProgressTone.ACTIVE;
        assert activeState.progress().equals("0/2");
        assert activeState.currentStep().equals("1. Rozpracované");
        var doneState = new TaskState("JIRA-4", "plan", null,
                java.util.List.of(new TaskState.Step(1, "Hotovo", "done")));
        assert doneState.progressTone() == TaskState.ProgressTone.COMPLETE;
        assert doneState.currentStep().equals("—");
        var completedWithBlocked = new TaskState("JIRA-5", "done", null, java.util.List.of(
                new TaskState.Step(1, "Blokovaný", "blocked")));
        assert completedWithBlocked.progressTone() == TaskState.ProgressTone.BLOCKED;
        var waitingState = new TaskState("JIRA-6", "intake", null, java.util.List.of());
        assert waitingState.progressTone() == TaskState.ProgressTone.WAITING;
        var mutableSteps = new java.util.ArrayList<TaskState.Step>();
        mutableSteps.add(new TaskState.Step(1, "Krok", "done"));
        var immutableState = new TaskState("JIRA-7", "review", null, mutableSteps);
        mutableSteps.clear();
        assert immutableState.progress().equals("1/1");
    }

    @Test
    public void copiesStepsAndPrioritizesBlockedState() {
        var steps = new java.util.ArrayList<TaskState.Step>();
        steps.add(new TaskState.Step(1, "Blokovaný", "blocked"));
        var state = new TaskState("DEMO-100", "done", null, steps);
        steps.clear();
        assert state.steps().size() == 1;
        assert state.progressTone() == TaskState.ProgressTone.BLOCKED;
    }
}
