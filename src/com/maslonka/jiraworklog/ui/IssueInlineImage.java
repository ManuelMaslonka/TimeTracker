package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;

import javax.swing.*;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

final class IssueInlineImage {
    private IssueInlineImage() {}

    static JLabel create(JiraImageAttachment image) {
        var label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(image.filename());
        label.setToolTipText(image.filename());
        label.getAccessibleContext().setAccessibleName(image.filename());
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.setFocusable(true);
        return label;
    }

    static void bind(JLabel label, Runnable open) {
        label.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1) open.run();
            }
        });
        label.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "preview");
        label.getActionMap().put("preview", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { open.run(); }
        });
    }
}
