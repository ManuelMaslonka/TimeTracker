package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;

import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogEdits {
    private final Project project;
    private final WorklogTable table;
    private final BiConsumer<WorklogChange, String> submit;

    WorklogEdits(Project project, WorklogTable table, BiConsumer<WorklogChange, String> submit) {
        this.project = project;
        this.table = table;
        this.submit = submit;
    }

    void logTime(DayEntriesPanel.Selection selection, WorklogEntry entry, LocalTime from, String until,
                         WorklogInterval proposal) {
        var draft = WorklogDialogs.logTime(project, selection.key(), selection.day(), entry, from, until, proposal);
        if (draft != null) {
            if (entry == null) {
                String site = JiraConnection.configuredSite();
                String summary = table.summaryForIssue(draft.key());
                submit.accept(jira -> {
                    jira.add(draft.key(), draft.interval());
                    SwingUtilities.invokeLater(() -> IssueShortcuts.remember(site,
                            new WorklogGateway.IssueMatch(draft.key(), summary)));
                }, text("time.logged"));
            } else {
                submit.accept(jira -> jira.update(draft.key(), entry, draft.interval()), text("worklog.updated"));
            }
        }
    }

    void deleteEntry(DayEntriesPanel.Selection selection, WorklogEntry entry) {
        if (WorklogDialogs.confirmDelete(project, selection.key(), entry)) {
            submit.accept(jira -> jira.delete(selection.key(), entry), text("worklog.deleted"));
        }
    }

}
