package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import java.time.LocalDate;
import java.time.LocalTime;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailWorklogActions {
    private final Project project;
    private final IssueDetailSession session;
    private final Runnable refreshTimesheet;

    IssueDetailWorklogActions(Project project, IssueDetailSession session, Runnable refreshTimesheet) {
        this.project = project;
        this.session = session;
        this.refreshTimesheet = refreshTimesheet;
    }

    void log(IssueDetailLocation target) {
        if (target.disconnected()) return;
        var issue = target.issue();
        var draft = WorklogDialogs.logTimeForIssue(project, issue.key(), LocalDate.now(WorklogPeriod.ZONE), LocalTime.NOON);
        if (draft == null || target.disconnected()) return;
        IssueWorklogSubmission.run(project, jira -> jira.add(draft.key(), draft.interval()), () -> {
            String title = session.loaded == null ? issue.summary() : session.loaded.summary();
            IssueShortcuts.remember(target.site(), new IssueMatch(issue.key(), title));
            afterChange(target);
        }, target, text("log.time.label"));
    }

    void change(IssueWorklog worklog, boolean deleting) {
        var target = session.current;
        if (target == null || target.disconnected() || !worklog.own()) return;
        IssueWorklogEditDialog.open(project, target, worklog, deleting, () -> afterChange(target));
    }

    private void afterChange(IssueDetailLocation target) {
        refreshTimesheet.run();
        session.reopen(target, IssueDetailTabs.WORKLOG);
    }
}
