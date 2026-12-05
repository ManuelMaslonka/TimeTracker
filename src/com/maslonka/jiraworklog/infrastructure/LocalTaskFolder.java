package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.maslonka.jiraworklog.domain.TaskState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class LocalTaskFolder {
    private static final Gson GSON = new Gson();

    private LocalTaskFolder() {}

    private static TaskState read(Path file) throws IOException {
        var data = GSON.fromJson(Files.readString(file), TaskFile.class);
        if (data == null || data.key == null || data.key.isBlank() || data.phase == null
                || (data.plan_steps != null
                && data.plan_steps.stream().anyMatch(step -> step == null || step.status() == null))) {
            throw new IllegalArgumentException(text("incomplete.task.state"));
        }
        return new TaskState(data.key, data.phase, data.updated, data.plan_steps);
    }

    private record TaskFile(String key, String phase, String updated, List<TaskState.Step> plan_steps) {}

    private static Optional<Row> readRow(Path directory) {
        Path state = directory.resolve("state.json");
        if (!Files.isRegularFile(state)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Row(read(state), directory.resolve("03-progress.md")));
        } catch (IOException | JsonParseException | IllegalArgumentException _) {
            return Optional.empty();
        }
    }

    public static Snapshot load(Path root) {
        List<Row> rows = new ArrayList<>();
        int skipped = 0;
        try (var directories = Files.newDirectoryStream(root, Files::isDirectory)) {
            for (Path directory : directories) {
                Optional<Row> row = readRow(directory);
                if (row.isPresent()) {
                    rows.add(row.get());
                } else if (Files.isRegularFile(directory.resolve("state.json"))) {
                    skipped++;
                }
            }
        } catch (IOException | java.nio.file.DirectoryIteratorException _) {
            return new Snapshot(List.of(), text("could.not.read.the.tasks.folder") + root + ")");
        }
        rows.sort(Comparator.comparing((Row row) -> row.state().updated(),
                Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(row -> row.state().key()));
        String message = text("tasks") + rows.size() + ")";
        if (skipped > 0) {
            message += text("unreadable.states") + skipped + ")";
        }
        return new Snapshot(rows, message);
    }

    public record Row(TaskState state, Path progressFile) {}
    public record Snapshot(List<Row> rows, String message) {}

}
