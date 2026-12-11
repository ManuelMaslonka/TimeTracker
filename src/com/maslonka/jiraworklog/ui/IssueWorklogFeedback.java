package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWorklogFeedback {
    private IssueWorklogFeedback() {}

    static void start(IssueDetailView view) {
        view.summaryLog.setEnabled(false);
        view.tabs.log.setEnabled(false);
        view.footer.notice.setText(text("saving.changes.to.jira"));
    }

    static void finish(IssueDetailView view, boolean success, boolean sameIssue) {
        view.summaryLog.setEnabled(true);
        view.tabs.log.setEnabled(true);
        if (!sameIssue) return;
        view.footer.notice.setText(success ? "" :
                text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying"));
    }
}
