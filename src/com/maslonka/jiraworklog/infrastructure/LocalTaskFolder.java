package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.maslonka.jiraworklog.domain.TaskState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LocalTaskFolder {
    private LocalTaskFolder() {}

    public static Snapshot load(Path root) {
        List<Row> rows = new ArrayList<>();
        int skipped = 0;
        try (var directories = Files.newDirectoryStream(root, Files::isDirectory)) {
            for (Path directory : directories) {
                var row = LocalTaskStateReader.readRow(directory);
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
