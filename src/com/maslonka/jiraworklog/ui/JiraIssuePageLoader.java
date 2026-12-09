package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;

import java.util.Objects;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuePageLoader {
    private final Project project;
    private final JiraIssuesFilter filter;
    private int request;

    JiraIssuePageLoader(Project project, JiraIssuesFilter filter) {
        this.project = project;
        this.filter = filter;
    }

    void invalidate() { request++; }

    void load(JiraProjectControls controls, JiraIssuesFooter footer, String token,
              BiConsumer<String, JiraIssuePageRequest.PageResult> show) {
        int current = ++request;
        String site = JiraConnection.configuredSite();
        if (site == null) {
            footer.message(text("connect.to.jira.first"));
            return;
        }
        String input = controls == null ? "" : controls.key().strip();
        String jql;
        try {
            jql = filter.jql(input, controls != null && controls.mine());
        } catch (IllegalArgumentException ex) {
            footer.message(ex.getMessage());
            return;
        }
        if (controls != null && !input.isBlank()) controls.clearFilters();
        footer.loading();
        var app = ApplicationManager.getApplication();
        app.executeOnPooledThread(() -> {
            var result = JiraIssuePageRequest.fetch(site, jql, token, input);
            app.invokeLater(() -> {
                if (!project.isDisposed() && current == request && Objects.equals(site, JiraConnection.configuredSite())) {
                    show.accept(site, result);
                }
            });
        });
    }
}
