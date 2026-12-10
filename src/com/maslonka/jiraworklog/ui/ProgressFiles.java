package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;

import javax.swing.JButton;
import java.nio.file.Path;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressFiles {
    private ProgressFiles() {}

    static JButton action(ProgressTable table, ProgressTableModel model, String label, Consumer<Path> open) {
        var button = PluginButtons.button(text(label));
        button.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(_ -> button.setEnabled(table.getSelectedRow() >= 0));
        button.addActionListener(_ -> {
            int row = table.getSelectedRow();
            if (row >= 0) open.accept(model.rowAt(table.convertRowIndexToModel(row)).progressFile());
        });
        return button;
    }

    static void open(Project project, Path path) {
        var file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(path);
        if (file != null && !file.isDirectory()) new OpenFileDescriptor(project, file).navigate(true);
        else Messages.showWarningDialog(project, text("missing") + " " + path, "Jira Worklog Tracker");
    }
}
