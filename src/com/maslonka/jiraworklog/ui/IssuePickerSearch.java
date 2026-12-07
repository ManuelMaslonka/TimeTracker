package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerSearch {
    private final Project project;
    private final IssuePickerForm form;
    private final String site = JiraConnection.configuredSite();
    private Future<?> pending;
    private int generation;

    IssuePickerSearch(Project project, IssuePickerForm form) {
        this.project = project;
        this.form = form;
    }

    String site() { return site; }
    boolean started() { return generation != 0; }
    boolean currentSite() { return Objects.equals(site, JiraConnection.configuredSite()); }
    void cancel() {
        generation++;
        if (pending != null) pending.cancel(true);
    }

    void load(String input) {
        cancel();
        int request = generation;
        String term = input.strip();
        boolean assigned = term.isEmpty();
        form.results.groups.replace(List.of(), assigned, site);
        boolean disconnected = site == null || !currentSite();
        if (term.length() > 120 || disconnected) {
            form.status.setText(text(disconnected ? "connect.to.jira.first" : "enter.an.issue.key.or.summary.up.to.120.characters"));
            return;
        }
        form.status.setText(text(assigned ? "loading.assigned.issues" : "searching.jira.issues"));
        pending = ApplicationManager.getApplication().executeOnPooledThread(() ->
                IssuePickerLookup.find(site, term, assigned, (issues, message) -> {
                    if (request != generation || !form.isShowing() || project.isDisposed()) return;
                    form.results.groups.replace(issues, assigned, site);
                    form.status.setText(message);
                }));
    }
}
