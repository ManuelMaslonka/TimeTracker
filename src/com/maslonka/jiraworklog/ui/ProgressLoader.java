package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressLoader {
    private final Project project;
    private int generation;

    ProgressLoader(Project project) { this.project = project; }

    void reload(Runnable loading, Consumer<LocalTaskFolder.Snapshot> showSnapshot) {
        int request = ++generation;
        String folder = ProgressSettings.folder();
        if (folder.isBlank()) {
            showSnapshot.accept(new LocalTaskFolder.Snapshot(List.of(), text("choose.a.tasks.folder.in.progress.settings")));
            return;
        }
        Path root;
        try {
            root = Path.of(folder);
        } catch (java.nio.file.InvalidPathException _) {
            showSnapshot.accept(new LocalTaskFolder.Snapshot(List.of(), text("the.tasks.folder.path.is.invalid")));
            return;
        }
        loading.run();
        var application = ApplicationManager.getApplication();
        application.executeOnPooledThread(() -> {
            var snapshot = LocalTaskFolder.load(root);
            application.invokeLater(() -> {
                if (!project.isDisposed() && request == generation) {
                    showSnapshot.accept(snapshot);
                }
            });
        });
    }

}
