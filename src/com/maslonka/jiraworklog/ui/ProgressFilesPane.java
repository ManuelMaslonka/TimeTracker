package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.event.*;
import java.nio.file.Files;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressFilesPane extends JSplitPane {
    ProgressFilesPane(Project project, ProgressTable table, ProgressTableModel model) {
        super(HORIZONTAL_SPLIT);
        setResizeWeight(0.55);
        setLeftComponent(new JBScrollPane(table));
        var empty = new JPanel(new java.awt.BorderLayout());
        empty.add(new JLabel(text("progress.folder.empty"), SwingConstants.CENTER));
        setRightComponent(empty);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) setRightComponent(empty);
            else setRightComponent(tree(project, model.rowAt(table.convertRowIndexToModel(row)).progressFile().getParent()));
        });
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                int orientation = getWidth() < JBUI.scale(620) ? VERTICAL_SPLIT : HORIZONTAL_SPLIT;
                if (orientation != getOrientation()) { setOrientation(orientation); setDividerLocation(0.55); }
            }
        });
    }

    private static JBScrollPane tree(Project project, java.nio.file.Path folder) {
        var tree = new JTree(new DefaultTreeModel(new ProgressFolderNode(folder), true));
        tree.getAccessibleContext().setAccessibleName(text("open.progress.folder"));
        Runnable open = () -> {
            if (tree.getLastSelectedPathComponent() instanceof ProgressFolderNode node && Files.isRegularFile(node.path()))
                ProgressFiles.open(project, node.path());
        };
        ProgressTreeInput.bind(tree, open);
        return new JBScrollPane(tree);
    }
}
