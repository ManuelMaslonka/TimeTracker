package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesPanel extends JPanel {
    private final JiraIssuesTable table;
    private final JiraProjectControls controls;
    private final JiraIssuesFooter footer = new JiraIssuesFooter(this::loadNext);
    private final transient JiraIssuePageLoader loader;
    private final transient JiraIssuesPages pages;

    JiraIssuesPanel(Project project, JiraIssuesFilter filter, BiConsumer<String, DashboardIssue> showIssue) {
        super(new BorderLayout());
        var model = new JiraIssuesTableModel();
        table = new JiraIssuesTable(model, filter);
        pages = new JiraIssuesPages(table, model);
        loader = new JiraIssuePageLoader(project, filter);
        controls = filter == JiraIssuesFilter.PROJECT ? new JiraProjectControls(table, this::refresh, this::clearProject) : null;
        setOpaque(false);
        setBorder(JBUI.Borders.empty(6, 14));
        add(JiraIssuesSurface.create(table, filter, controls, footer), BorderLayout.CENTER);
        table.onOpen(() -> pages.open(showIssue));
        pages.clear(controls, footer);
    }

    void onRowsChanged(Runnable changed) { table.getModel().addTableModelListener(_ -> changed.run()); }
    java.util.stream.Stream<String> statuses() { return table.statuses(); }

    void search(java.util.function.Predicate<DashboardIssue> matches) {
        table.search(matches);
    }

    ListSelectionModel selectionModel() { return table.getSelectionModel(); }
    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
    void refresh() { pages.clear(controls, footer); load(null); }
    private void loadNext() { load(pages.nextToken()); }
    private void load(String token) {
        loader.load(controls, footer, token, (site, result) -> pages.show(site, result, controls, footer));
    }

    private void clearProject() {
        loader.invalidate();
        pages.clear(controls, footer);
        footer.message(text("dashboard.issue.hint"));
    }
}
