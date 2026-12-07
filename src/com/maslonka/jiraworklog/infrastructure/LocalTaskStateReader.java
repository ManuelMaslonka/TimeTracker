package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.maslonka.jiraworklog.domain.TaskState;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder.Row;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class LocalTaskStateReader {
    private static final Gson GSON = new Gson();

    private LocalTaskStateReader() {}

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

    static Optional<Row> readRow(Path directory) {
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

}
