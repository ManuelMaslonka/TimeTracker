package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;
import java.util.ArrayDeque;
import java.util.Deque;

final class IssueDetailNavigation {
    private final IssueDetailSession session;
    private final IssueDetailNavBar bar;
    private final Deque<IssueDetailLocation> history = new ArrayDeque<>();

    IssueDetailNavigation(IssueDetailSession session) {
        this.session = session;
        bar = session.view.header.navigation;
        bar.back.addActionListener(_ -> { if (!history.isEmpty()) session.load(history.pop()); });
    }

    int restoreCaret() { return session.current.caret(); }
    void updateBack() { bar.back.setVisible(!history.isEmpty()); }
    void onReturnToTimesheet(Runnable action) { bar.onReturnToTimesheet(action); }
    void onClose(Runnable action) {
        bar.close.addActionListener(_ -> {
            session.close();
            history.clear();
            bar.returnToTimesheet.setVisible(false);
            action.run();
        });
    }

    void open(String site, DashboardIssue issue) {
        bar.returnToTimesheet.setVisible(false);
        history.clear();
        session.load(new IssueDetailLocation(site, issue, 0));
    }

    void navigate(IssueReference reference) {
        var current = session.current;
        if (current == null || current.disconnected() || current.issue().key().equals(reference.key())) return;
        history.push(new IssueDetailLocation(current.site(), current.issue(), session.view.tabs.document.getCaretPosition()));
        openRelated(current.site(), reference);
    }

    private void openRelated(String site, IssueReference reference) {
        session.load(new IssueDetailLocation(site, new DashboardIssue(reference.key(), reference.summary(), "", "", reference.status(), null), 0));
    }
}
