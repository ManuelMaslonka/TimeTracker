package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.TaskState;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

public class TaskStateTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();
    @Test
    public void loadsAndOrdersTaskStates() throws Exception {
        Path root = temp.newFolder().toPath();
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
        assert snapshot.message().contains("Unreadable states (2)");
        var first = snapshot.rows().getFirst();
        assert first.state().key().equals("DEMO-100");
        assert first.state().progress().equals("1/2");
        assert first.state().currentStep().equals("2. Oprava (blocked)");
        assert first.progressFile().equals(active.resolve("03-progress.md"));
        assert snapshot.rows().getLast().state().progress().equals("—");
        assert first.state().progressTone() == TaskState.ProgressTone.BLOCKED;
        var missingFolder = LocalTaskFolder.load(root.resolve("missing"));
        assert missingFolder.rows().isEmpty();
        assert missingFolder.message().contains("Could not read");
    }

}
