package com.maslonka.jiraworklog.ui;

import com.intellij.ui.table.JBTable;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueWorklog;

import javax.swing.*;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueWorklogActions {
    private IssueWorklogActions() {}

    static void addTo(JPanel commands, JBTable table, List<IssueWorklog> worklogs,
                                        java.util.function.Consumer<IssueWorklog> editEntry,
                                        java.util.function.Consumer<IssueWorklog> deleteEntry) {
        var edit = PluginButtons.button(text("edit"), com.intellij.icons.AllIcons.Actions.Edit);
        var delete = PluginButtons.button(text("delete"), com.intellij.icons.AllIcons.General.Delete);
        edit.setEnabled(false);
        delete.setEnabled(false);
        commands.add(edit);
        commands.add(delete);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        java.util.function.Supplier<IssueWorklog> selected = () -> {
            int row = table.getSelectedRow();
            return row < 0 ? null : worklogs.get(table.convertRowIndexToModel(row));
        };
        table.getSelectionModel().addListSelectionListener(_ -> {
            var entry = selected.get();
            edit.setEnabled(entry != null && entry.own());
            delete.setEnabled(entry != null && entry.own());
        });
        edit.addActionListener(_ -> {
            var entry = selected.get();
            if (entry != null && entry.own()) editEntry.accept(entry);
        });
        delete.addActionListener(_ -> {
            var entry = selected.get();
            if (entry != null && entry.own()) deleteEntry.accept(entry);
        });
    }

}
