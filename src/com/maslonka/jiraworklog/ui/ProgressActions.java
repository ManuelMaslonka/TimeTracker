package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;

import javax.swing.*;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressActions extends JPanel {
    private final JButton refresh = PluginButtons.button(text("refresh"));
    private final JButton logTime = PluginButtons.button(text("log.time"));
    private final ProgressTable table;
    private final ProgressTableModel model;

    ProgressActions(Project project, ProgressTable table, ProgressTableModel model, Runnable reload) {
        super(new CommandRow());
        this.table = table;
        this.model = model;
        add(refresh);
        add(ProgressFiles.action(table, model, "open.progress.file", path -> ProgressFiles.open(project, path)));
        add(ProgressFiles.action(table, model, "open.progress.folder", path -> ProgressFolderDialog.open(project, path.getParent())));
        logTime.setToolTipText(text("log.time.in.jira.for.the.selected.issue"));
        add(logTime);
        refresh.addActionListener(_ -> reload.run());
    }

    void onLogTime(Consumer<String> openWorklog) {
        logTime.addActionListener(_ -> {
            int selected = table.getSelectedRow();
            openWorklog.accept(selected < 0 ? "" : model.rowAt(selected).state().key());
        });
    }

    void loading(boolean loading) { refresh.setEnabled(!loading); }

}
