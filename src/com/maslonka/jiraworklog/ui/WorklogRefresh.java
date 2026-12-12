package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.maslonka.jiraworklog.infrastructure.JiraHttpFailure;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogRefresh {
    private WorklogRefresh() {}

    static void start(String site, WorklogPeriod period, com.maslonka.jiraworklog.ui.WorklogChange change, String success, Consumer<Result> show) {
        var app = ApplicationManager.getApplication();
        app.executeOnPooledThread(() -> {
            var result = load(site, period, change, success);
            app.invokeLater(() -> show.accept(result));
        });
    }

    private static Result load(String site, WorklogPeriod requested, com.maslonka.jiraworklog.ui.WorklogChange change, String success) {
        WorklogReport report = null;
        String message;
        boolean written = false;
        boolean submitting = change != null;
        boolean connectionNeeded = false;
        try {
            WorklogGateway jira = com.maslonka.jiraworklog.ui.JiraConnection.connect(site);
            if (jira == null) {
                return new Result(null, text("unable.to.load.the.saved.token.reconnect.to.jira"), true, false);
            }
            if (change != null) {
                change.apply(jira);
                written = true;
            }
            report = jira.report(requested);
            message = (written ? success + " · " : "") + text("issues") + report.issues().size()
                    + text("click.a.day.cell.or.press.enter.to.open.entries");
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            connectionNeeded = ex instanceof JiraHttpFailure failure && failure.statusCode() == 401;
            message = com.maslonka.jiraworklog.ui.WorklogRefreshMessage.failure(ex, written, submitting, success);
        }
        return new Result(report, message, connectionNeeded, written);
    }
    record Result(WorklogReport report, String message, boolean needsConnection, boolean written) {}
}
