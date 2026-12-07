package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesPages {
    private final JiraIssuesTable table;
    private final JiraIssuesTableModel model;
    private String nextToken;
    private String loadedSite;

    JiraIssuesPages(JiraIssuesTable table, JiraIssuesTableModel model) {
        this.table = table;
        this.model = model;
    }

    String nextToken() { return nextToken; }

    void clear(JiraProjectControls controls, JiraIssuesFooter footer) {
        nextToken = null;
        footer.clear();
        replace(List.of(), controls);
    }

    void show(String site, JiraIssuePageRequest.PageResult loaded, JiraProjectControls controls, JiraIssuesFooter footer) {
        var result = loaded.page();
        if (result == null) {
            footer.message(loaded.error());
        } else {
            loadedSite = site;
            replace(result.issues(), controls);
            nextToken = result.nextToken();
            footer.page(result.issues().isEmpty(), !result.issues().isEmpty() && controls != null && nextToken != null);
        }
        footer.next(nextToken != null);
    }

    private void replace(List<DashboardIssue> issues, JiraProjectControls controls) {
        table.replace(issues);
        table.getEmptyText().setText(controls != null && !issues.isEmpty() ? text("dashboard.filter.no.matches") : "");
        if (controls != null) controls.show(issues);
        table.getParent().revalidate();
    }

    void open(BiConsumer<String, DashboardIssue> showIssue) {
        int row = table.getSelectedRow();
        if (row >= 0 && loadedSite != null && Objects.equals(loadedSite, JiraConnection.configuredSite())) {
            showIssue.accept(loadedSite, model.issueAt(table.convertRowIndexToModel(row)));
        }
    }
}
