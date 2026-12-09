package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;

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
        JButton open = PluginButtons.button(text("open.progress.file"));
        add(refresh);
        add(open);
        logTime.setToolTipText(text("log.time.in.jira.for.the.selected.issue"));
        add(logTime);
        open.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(_ -> open.setEnabled(table.getSelectedRow() >= 0));
        open.addActionListener(_ -> openFile(project));

        refresh.addActionListener(_ -> reload.run());
    }

    void onLogTime(Consumer<String> openWorklog) {
        logTime.addActionListener(_ -> {
            int selected = table.getSelectedRow();
            openWorklog.accept(selected < 0 ? "" : model.rowAt(selected).state().key());
        });
    }

    void loading(boolean loading) { refresh.setEnabled(!loading); }

    private void openFile(Project project) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return;
        }
        var progress = model.rowAt(selected).progressFile();
        var file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(progress);
        if (file != null && !file.isDirectory()) {
            new OpenFileDescriptor(project, file).navigate(true);
        } else {
            Messages.showWarningDialog(project, text("missing") + " " + progress, "Jira Worklog Tracker");
        }
    }
}
