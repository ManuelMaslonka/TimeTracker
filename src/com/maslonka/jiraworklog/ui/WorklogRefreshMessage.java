package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraHttpFailure;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogRefreshMessage {
    private WorklogRefreshMessage() {}

    static String failure(Exception exception, boolean written, boolean submitting, String success) {
        String detail = exception instanceof JiraHttpFailure
                ? exception.getMessage() : text("check.your.jira.connection.and.permissions");
        if (written) {
            return success + text("could.not.refresh.the.timesheet");
        }
        if (submitting) {
            return text("could.not.confirm.the.change.check.the.worklog.in.jira.before.retrying") + " " + detail;
        }
        return text("could.not.load.the.timesheet") + " " + detail;
    }

}
