package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

final class IssueDetailAsync {
    private final Project project;
    private SwingWorker<IssueDetailLoader.LoadedIssue, Void> pending;

    IssueDetailAsync(Project project) { this.project = project; }
    void cancel() { if (pending != null) pending.cancel(true); }

    void load(IssueDetailLocation location, Consumer<IssueDetailLoader.LoadedIssue> show, Runnable error) {
        cancel();
        pending = new SwingWorker<>() {
            @Override protected IssueDetailLoader.LoadedIssue doInBackground() throws Exception {
                return IssueDetailLoader.fetch(location.site(), location.issue().key());
            }

            @Override protected void done() {
                if (this != pending || isCancelled() || project.isDisposed() || location.disconnected()) return;
                try {
                    var data = get();
                    show.accept(data);
                    IssueShortcuts.remember(location.site(), new IssueMatch(data.issue().key(), data.issue().summary()));
                } catch (InterruptedException _) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException _) {
                    error.run();
                }
            }
        };
        pending.execute();
    }
}
