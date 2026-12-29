package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailView {
    final IssueDetailHeader header = new IssueDetailHeader();
    final IssueDetailFooter footer = new IssueDetailFooter();
    final IssueDetailTabs tabs = new IssueDetailTabs();
    final JButton summaryLog = PluginButtons.button(text("log.time.label"), Look.icon("clock"));
    final JButton editEstimates = PluginButtons.button(text("issue.estimate.edit"), com.intellij.icons.AllIcons.Actions.Edit);
    final IssueTimeSummary timeSummary = new IssueTimeSummary(editEstimates);

    JPanel overview() {
        var overview = new JPanel(new BorderLayout());
        overview.setOpaque(false);
        header.navigation.addIssueActions(footer.watch, footer.copy, footer.copyCommit, footer.browse);
        var log = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING, com.intellij.util.ui.JBUI.scale(6), com.intellij.util.ui.JBUI.scale(3)));
        log.setOpaque(false);
        log.add(summaryLog);
        header.navigation.add(log, BorderLayout.EAST);
        overview.add(header, BorderLayout.NORTH);
        var estimates = new JPanel(new BorderLayout());
        estimates.setOpaque(false);
        estimates.setBorder(com.intellij.util.ui.JBUI.Borders.empty(8, 6, 12, 6));
        estimates.add(timeSummary);
        overview.add(estimates, BorderLayout.CENTER);
        return overview;
    }

    void loading(DashboardIssue issue) {
        summaryLog.setVisible(false);
        tabs.reset();
        timeSummary.clear();
        header.loading(issue);
        footer.loading();
    }

    void show(IssueDetailLoader.LoadedIssue data, IssueDetailNavigation navigation, IssueDetailWorklogActions actions, IssueDetailLocation location, Runnable reload) {
        var issue = data.issue();
        header.show(issue);
        summaryLog.setVisible(true);
        header.sprint.showCurrent(data.sprint());
        IssueDescription.render(tabs.document, issue, data.children(), navigation::navigate, location, reload);
        tabs.show(data, actions);
        timeSummary.showEstimates(issue, data.entries());
        var document = tabs.document;
        document.setCaretPosition(Math.min(navigation.restoreCaret(), document.getDocument().getLength()));
        footer.ready();
        footer.watch.showState(issue.watching());
    }
}
