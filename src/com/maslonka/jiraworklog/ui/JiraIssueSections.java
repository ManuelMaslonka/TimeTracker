package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.BoxLayout;
import javax.swing.ScrollPaneConstants;
import java.util.ArrayList;


final class JiraIssueSections {
    private final ArrayList<JiraIssuesPanel> sections = new ArrayList<>();

    IssueSplitPane create(Project project, JiraIssueDetailPanel detail) {
        var dashboard = new IssueSurface(null);
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));
        var search = TimesheetFilters.searchField(12);
        search.getEmptyText().setText(com.maslonka.jiraworklog.i18n.Texts.text("dashboard.filter.search"));
        var status = new IssueFilterMenu(com.maslonka.jiraworklog.i18n.Texts.text("status"),
                _ -> JiraIssueIcons.STATUS, this::filter, this::refresh);
        this.query = search;
        this.statusFilter = status;
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent event) { filter(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent event) { filter(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent event) { filter(); }
        });
        var filters = new javax.swing.JPanel(new java.awt.BorderLayout(com.intellij.util.ui.JBUI.scale(8), 0)) {
            @Override public java.awt.Dimension getMaximumSize() {
                return new java.awt.Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        search.getAccessibleContext().setAccessibleName(search.getEmptyText().getText());
        filters.setBorder(com.intellij.util.ui.JBUI.Borders.empty(0, 14, 8, 14));
        filters.add(search, java.awt.BorderLayout.CENTER);
        // The text field keeps room around itself for its focus ring.
        var choice = new javax.swing.JPanel(new java.awt.BorderLayout());
        choice.setBorder(com.intellij.util.ui.JBUI.Borders.empty(3, 0));
        choice.add(status);
        filters.add(choice, java.awt.BorderLayout.EAST);
        dashboard.setBorder(com.intellij.util.ui.JBUI.Borders.empty(14, 0));
        dashboard.add(filters);
        var scroll = new JBScrollPane(dashboard);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        var detailScroll = new JBScrollPane(detail);
        detailScroll.setBorder(null);
        var split = new IssueSplitPane(scroll, detailScroll);
        for (var filter : JiraIssuesFilter.values()) {
            var section = new JiraIssuesPanel(project, filter, (site, issue) -> {
                split.showDetail();
                detail.open(site, issue);
            });
            section.onRowsChanged(() -> status.options(sections.stream().flatMap(JiraIssuesPanel::statuses)
                    .filter(value -> !value.isBlank()).toList()));
            sections.add(section);
            dashboard.add(section);
        }
        var issueSelections = sections.stream().map(JiraIssuesPanel::selectionModel).toList();
        JiraIssueSelections.link(issueSelections);
        detail.onClose(() -> {
            issueSelections.forEach(javax.swing.ListSelectionModel::clearSelection);
            split.closeDetail();
        });
        return split;
    }

    private com.intellij.ui.components.JBTextField query;
    private IssueFilterMenu statusFilter;

    private void filter() {
        String term = query.getText().strip().toLowerCase(java.util.Locale.ROOT);
        sections.forEach(section -> section.search(issue -> statusFilter.matches(issue.status())
                && (issue.key() + " " + issue.summary()).toLowerCase(java.util.Locale.ROOT).contains(term)));
    }

    void refresh() { sections.forEach(JiraIssuesPanel::refresh); }
}
