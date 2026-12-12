package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailView {
    final IssueDetailHeader header = new IssueDetailHeader();
    final IssueDetailFooter footer = new IssueDetailFooter();
    final IssueDetailTabs tabs = new IssueDetailTabs();
    final JButton summaryLog = PluginButtons.button(text("log.time.label"), com.intellij.icons.AllIcons.General.History);
    final JButton editEstimates = PluginButtons.button(text("issue.estimate.edit"), com.intellij.icons.AllIcons.Actions.Edit);
    final IssueTimeSummary timeSummary = new IssueTimeSummary(summaryLog, editEstimates);

    JPanel overview() {
        var overview = new JPanel(new BorderLayout());
        overview.setOpaque(false);
        header.navigation.addIssueActions(footer.copyCommit, footer.watch, footer.copy, footer.browse);
        overview.add(header, BorderLayout.NORTH);
        overview.add(timeSummary, BorderLayout.CENTER);
        return overview;
    }

    void loading(DashboardIssue issue) {
        tabs.reset();
        timeSummary.clear();
        header.loading(issue);
        footer.loading();
    }

    void show(IssueDetailLoader.LoadedIssue data, IssueDetailNavigation navigation, IssueDetailWorklogActions actions, IssueDetailLocation location, Runnable reload) {
        var issue = data.issue();
        header.show(issue);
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
