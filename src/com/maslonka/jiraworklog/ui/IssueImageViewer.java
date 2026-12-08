package com.maslonka.jiraworklog.ui;

import javax.swing.*;

final class IssueImageViewer {
    private IssueImageViewer() {}

    static void open(IssueImageGallery gallery, int initialIndex) {
        var anchor = gallery.labels().get(initialIndex);
        var bounds = anchor.getGraphicsConfiguration().getBounds();
        var dialog = new JDialog(SwingUtilities.getWindowAncestor(anchor), java.awt.Dialog.ModalityType.DOCUMENT_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        if (!gallery.show(dialog, initialIndex)) {
            dialog.dispose();
            return;
        }
        int[] index = {initialIndex};
        bind(dialog, "LEFT", () -> move(dialog, gallery, index, -1));
        bind(dialog, "RIGHT", () -> move(dialog, gallery, index, 1));
        bind(dialog, "ESCAPE", dialog::dispose);
        dialog.setSize(bounds.width * 9 / 10, bounds.height * 17 / 20);
        dialog.setLocationRelativeTo(anchor);
        dialog.setVisible(true);
    }

    private static void move(JDialog dialog, IssueImageGallery gallery, int[] index, int offset) {
        int next = index[0] + offset;
        if (gallery.show(dialog, next)) index[0] = next;
    }

    private static void bind(JDialog dialog, String key, Runnable action) {
        dialog.getRootPane().registerKeyboardAction(_ -> action.run(), KeyStroke.getKeyStroke(key),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
}
