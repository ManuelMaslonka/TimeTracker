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
        var scroll = new JBScrollPane(dashboard);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        var detailScroll = new JBScrollPane(detail);
        detailScroll.setBorder(null);
        var split = new IssueSplitPane(scroll, detailScroll);
        for (var filter : JiraIssuesFilter.values()) {
            var section = new JiraIssuesPanel(project, filter, (site, issue) -> {
                split.showDetail();
                detail.open(site, issue);
            });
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

    void refresh() { sections.forEach(JiraIssuesPanel::refresh); }
}
