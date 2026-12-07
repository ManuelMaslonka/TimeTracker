package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.AssignableUser;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeSearch {
    private final String site;
    private final String key;
    private final JiraAssigneeForm form;
    private final BooleanSupplier disposed;

    JiraAssigneeSearch(String site, String key, JiraAssigneeForm form, BooleanSupplier disposed) {
        this.site = site;
        this.key = key;
        this.form = form;
        this.disposed = disposed;
    }
    private SwingWorker<List<AssignableUser>, Void> active;

    void cancel() {
        if (active != null) active.cancel(true);
    }

    void load() {
        cancel();
        form.model().clear();
        String term = form.query().getText().strip();
        form.notice().setText(text("issue.detail.searching.people"));
        active = new SwingWorker<>() {
            @Override protected List<AssignableUser> doInBackground() throws Exception {
                return JiraAssigneeUpdate.connect(site).assignees().assignableUsers(key, term);
            }

            @Override protected void done() {
                if (!isCancelled() && this == active && !disposed.getAsBoolean()) {
                    JiraAssigneeSearchResults.show(this, form);
                }
            }
        };
        active.execute();
    }
}
