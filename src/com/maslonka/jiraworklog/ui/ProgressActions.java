package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.icons.AllIcons;
import com.intellij.ui.JBColor;

import javax.swing.*;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressActions extends JPanel {
    private final JButton refresh = PluginButtons.compact(AllIcons.Actions.Refresh, text("refresh"));
    private final JButton logTime = PluginButtons.button(text("log.time"), AllIcons.General.Add);
    private final ProgressTable table;
    private final ProgressTableModel model;

    ProgressActions(Project project, ProgressTable table, ProgressTableModel model, Runnable reload) {
        super(new CommandRow());
        this.table = table;
        this.model = model;
        add(refresh);
        var openFile = ProgressFiles.action(table, model, "open.progress.file", path -> ProgressFiles.open(project, path));
        openFile.setIcon(AllIcons.FileTypes.Text);
        add(openFile);
        for (var button : java.util.List.of(refresh, openFile, logTime)) button.setForeground(JBColor.foreground());
        logTime.setToolTipText(text("log.time.in.jira.for.the.selected.issue"));
        add(logTime);
        refresh.addActionListener(_ -> reload.run());
    }

    void onLogTime(Consumer<String> openWorklog) {
        logTime.addActionListener(_ -> {
            int selected = table.getSelectedRow();
            openWorklog.accept(selected < 0 ? "" : model.rowAt(table.convertRowIndexToModel(selected)).state().key());
        });
    }

    void loading(boolean loading) { refresh.setEnabled(!loading); }

}
