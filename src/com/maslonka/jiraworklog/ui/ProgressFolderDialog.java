package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import com.intellij.openapi.ui.DialogWrapper;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressFolderDialog {
    private ProgressFolderDialog() {}

    static void open(Project project, Path folder) {
        var tree = new JTree(new DefaultTreeModel(new ProgressFolderNode(folder), true));
        tree.getAccessibleContext().setAccessibleName(text("open.progress.folder"));
        var scroll = new JBScrollPane(tree);
        scroll.setPreferredSize(JBUI.size(480, 340));
        var panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        var dialog = new FormDialog(project, folder.getFileName().toString(), text("progress.folder.open.file"), panel) {
            @Override public JComponent getPreferredFocusedComponent() { return tree; }
            @Override protected ValidationInfo doValidate() {
                return selectedFile(tree) == null ? new ValidationInfo(text("progress.folder.select.file"), tree) : null;
            }
        };
        tree.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2 && selectedFile(tree) != null
                        && java.util.Objects.equals(tree.getPathForLocation(event.getX(), event.getY()), tree.getSelectionPath())) {
                    dialog.close(DialogWrapper.OK_EXIT_CODE);
                }
            }
        });
        if (dialog.showAndGet()) {
            var path = selectedFile(tree);
            if (path != null) ProgressFiles.open(project, path);
        }
    }

    private static Path selectedFile(JTree tree) {
        return tree.getLastSelectedPathComponent() instanceof ProgressFolderNode node
                && Files.isRegularFile(node.path()) ? node.path() : null;
    }
}
