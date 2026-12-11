package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import com.maslonka.jiraworklog.infrastructure.JiraWorklogs;
import java.io.IOException;


final class IssueWorklogSubmission {
    private boolean busy;

    boolean busy() { return busy; }

    void run(Project project, Change change, IssueDetailLocation target, java.util.function.Consumer<Boolean> finish) {
        busy = true;
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                change.apply(JiraConnection.require(target.site()));
                return null;
            }

            @Override protected void done() {
                busy = false;
                if (project.isDisposed()) return;
                boolean success = false;
                try {
                    get();
                    success = true;
                } catch (InterruptedException _) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException _) {
                    // The view shows an unconfirmed save and keeps the original data.
                }
                finish.accept(success);
            }
        }.execute();
    }

    interface Change {
        void apply(JiraWorklogs jira) throws IOException, InterruptedException;
    }
}
