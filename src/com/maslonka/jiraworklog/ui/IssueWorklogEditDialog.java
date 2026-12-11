package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import java.time.LocalTime;


final class IssueWorklogEditDialog {
    private IssueWorklogEditDialog() {}

    static void open(Project project, IssueDetailLocation target, IssueWorklog worklog, boolean deleting, java.util.function.Consumer<IssueWorklogSubmission.Change> submit) {
        String key = target.issue().key();
        var entry = worklog.entry();
        var draft = deleting ? null : WorklogDialogs.logTime(project, key, entry.day(), entry, LocalTime.NOON, null, null);
        if (deleting ? !WorklogDialogs.confirmDelete(project, key, entry) : draft == null) return;
        if (target.disconnected()) return;
        submit.accept(jira -> {
            if (deleting) jira.issueTimes().deleteOwnWorklog(key, worklog);
            else jira.issueTimes().editOwnWorklog(key, worklog, draft.interval());
        });
    }
}
