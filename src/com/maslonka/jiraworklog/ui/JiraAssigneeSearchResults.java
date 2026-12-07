package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.AssignableUser;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeSearchResults {
    private JiraAssigneeSearchResults() {}

    static void show(SwingWorker<List<AssignableUser>, Void> worker, JiraAssigneeForm form) {
        try {
            var found = worker.get();
            found.forEach(form.model()::addElement);
            form.notice().setText(found.isEmpty() ? text("issue.detail.no.people") : "");
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException _) {
            form.notice().setText(text("issue.detail.people.error"));
        }
    }
}
