package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.TaskState;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class TaskStateTest {
    @Test
    public void loadsAndOrdersTaskStates() throws Exception {
        Path root = Files.createTempDirectory("ris-tasks-test");
        try {
            Path active = Files.createDirectory(root.resolve("DEMO-100"));
            Path older = Files.createDirectory(root.resolve("DEMO-101"));
            Path broken = Files.createDirectory(root.resolve("DEMO-102"));
            Path invalid = Files.createDirectory(root.resolve("DEMO-103"));
            Files.writeString(active.resolve("state.json"), """
                    {"key":"DEMO-100","phase":"implement","updated":"2026-12-05T10:00",
                     "plan_steps":[{"n":1,"title":"Test","status":"done"},
                                   {"n":2,"title":"Oprava","status":"blocked"}]}
                    """);
            Files.writeString(older.resolve("state.json"), """
                    {"key":"DEMO-101","phase":"analysis"}
                    """);
            Files.writeString(broken.resolve("state.json"), "{");
            Files.writeString(invalid.resolve("state.json"), """
                    {"key":"DEMO-103","phase":"plan","plan_steps":[{"n":1,"title":"Missing status"}]}
                    """);
            var snapshot = LocalTaskFolder.load(root);
            assert snapshot.rows().size() == 2;
            assert snapshot.message().contains("Nečitateľné stavy (2)");
            var first = snapshot.rows().getFirst();
            assert first.state().key().equals("DEMO-100");
            assert first.state().progress().equals("1/2");
            assert first.state().currentStep().equals("2. Oprava (blokovaný)");
            assert first.progressFile().equals(active.resolve("03-progress.md"));
            assert snapshot.rows().getLast().state().progress().equals("—");
            assert first.state().progressTone() == TaskState.ProgressTone.BLOCKED;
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
            var missingFolder = LocalTaskFolder.load(root.resolve("missing"));
            assert missingFolder.rows().isEmpty();
            assert missingFolder.message().contains("nepodarilo načítať");
        } finally {
            try (var paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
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
