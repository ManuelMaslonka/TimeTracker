package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import java.time.LocalDate;
import java.time.LocalTime;


final class IssueDetailWorklogActions {
    private final Project project;
    private final IssueDetailSession session;
    private final Runnable refreshTimesheet;
    private final IssueWorklogSubmission submission = new IssueWorklogSubmission();

    IssueDetailWorklogActions(Project project, IssueDetailSession session, Runnable refreshTimesheet) {
        this.project = project;
        this.session = session;
        this.refreshTimesheet = refreshTimesheet;
    }

    void log(IssueDetailLocation target) {
        if (target.disconnected() || submission.busy()) return;
        var issue = target.issue();
        var draft = WorklogDialogs.logTimeForIssue(project, issue.key(), LocalDate.now(WorklogPeriod.ZONE), LocalTime.NOON);
        if (draft == null || target.disconnected()) return;
        String title = session.loaded == null ? issue.summary() : session.loaded.summary();
        submit(target, jira -> jira.add(draft.key(), draft.interval()),
                () -> IssueShortcuts.remember(target.site(), new IssueMatch(issue.key(), title)));
    }

    void change(IssueWorklog worklog, boolean deleting) {
        var target = session.current;
        if (target == null || target.disconnected() || !worklog.own() || submission.busy()) return;
        IssueWorklogEditDialog.open(project, target, worklog, deleting, change -> submit(target, change, () -> {}));
    }

    private void submit(IssueDetailLocation target, IssueWorklogSubmission.Change change, Runnable saved) {
        IssueWorklogFeedback.start(session.view);
        submission.run(project, change, target, success -> {
            boolean sameIssue = target == session.current && !target.disconnected();
            IssueWorklogFeedback.finish(session.view, success, sameIssue);
            if (!success || target.disconnected()) return;
            saved.run();
            refreshTimesheet.run();
            if (sameIssue) session.reopen(target, IssueDetailTabs.WORKLOG);
        });
    }
}
