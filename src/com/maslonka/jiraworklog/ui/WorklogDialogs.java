package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import java.time.LocalDate;
import java.time.LocalTime;

final class WorklogDialogs {
    private WorklogDialogs() {}

    static LocalDate chooseStart(Project project, LocalDate current, WorklogPeriod.Mode mode) {
        var calendar = new PeriodCalendar(current, mode, LocalDate::now);
        var dialog = new FormDialog(project, text("period.start"), text("apply"), calendar) {};
        return dialog.showAndGet() ? calendar.selected() : null;
    }

    static Draft logTime(Project project, String key, LocalDate day, WorklogEntry entry,
                         LocalTime start, String end, WorklogInterval proposal) {
        return WorklogEntryDialog.show(project, key, entry, new WorklogTimeFields(day, entry, start, end, proposal), entry == null);
    }

    static Draft logTimeForIssue(Project project, String key, LocalDate day, LocalTime start) {
        return WorklogEntryDialog.show(project, key, null, new WorklogTimeFields(day, null, start, null, null), false);
    }

    static boolean confirmDelete(Project project, String key, WorklogEntry entry) {
        String question = text("delete.worklog") + entry.id() + text("on") + " " + key + text("from") + " "
                + entry.day() + " (" + entry.duration().exact() + ")?";
        return Messages.showYesNoDialog(project, question, text("delete.jira.worklog"),
                text("delete"), text("cancel"), Messages.getWarningIcon()) == Messages.YES;
    }

    record Draft(String key, WorklogInterval interval) {}
}
