package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;
import java.time.LocalTime;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWorklogEditDialog {
    private IssueWorklogEditDialog() {}

    static void open(Project project, IssueDetailLocation target, IssueWorklog worklog, boolean deleting, Runnable success) {
        String key = target.issue().key();
        var entry = worklog.entry();
        var draft = deleting ? null : WorklogDialogs.logTime(project, key, entry.day(), entry, LocalTime.NOON, null, null);
        if (deleting ? !WorklogDialogs.confirmDelete(project, key, entry) : draft == null) return;
        if (target.disconnected()) return;
        IssueWorklogSubmission.run(project, jira -> {
            if (deleting) jira.issueTimes().deleteOwnWorklog(key, worklog);
            else jira.issueTimes().editOwnWorklog(key, worklog, draft.interval());
        }, success, target, text(deleting ? "delete" : "edit"));
    }
}
