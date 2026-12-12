package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.event.*;

final class ProgressTreeInput {
    static void bind(JTree tree, Runnable open) {
        tree.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2
                        && java.util.Objects.equals(tree.getPathForLocation(event.getX(), event.getY()), tree.getSelectionPath()))
                    open.run();
            }
        });
        tree.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "open-progress-file");
        tree.getActionMap().put("open-progress-file", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { open.run(); }
        });
    }
}
