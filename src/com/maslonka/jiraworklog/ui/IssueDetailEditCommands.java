package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;

final class IssueDetailEditCommands {
    private IssueDetailEditCommands() {}

    static void estimates(Project project, IssueDetailSession session, IssueDetailLocation target, Runnable refreshLists) {
        if (session.loaded == null || target.disconnected()) return;
        int tab = session.view.tabs.getSelectedIndex();
        if (JiraEstimateDialog.open(project, target.site(), session.loaded)) {
            refreshLists.run();
            session.reopen(target, tab);
        }
    }

    static void comment(Project project, IssueDetailSession session, IssueDetailLocation target) {
        if (JiraCommentDialog.open(project, target.site(), target.issue().key())) {
            session.reopen(target, IssueDetailTabs.COMMENTS);
            session.view.tabs.scrollToComments = true;
        }
    }
}
