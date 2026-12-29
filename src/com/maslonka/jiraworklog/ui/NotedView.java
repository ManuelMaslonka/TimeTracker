package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import static com.maslonka.jiraworklog.i18n.Texts.text;

/** A view as high as its content with one line of help right below it. */
final class NotedView extends JPanel {
    private final JScrollPane view;
    private final JLabel note;

    NotedView(JScrollPane view, String hint) {
        super(null);
        this.view = view;
        setOpaque(false);
        note = new JLabel(text(hint), Look.icon("info"), JLabel.LEADING);
        note.setToolTipText(text(hint));
        note.setIconTextGap(JBUI.scale(8));
        note.setFont(Look.small(note.getFont()));
        note.setForeground(Look.MUTED);
        note.setBorder(JBUI.Borders.empty(7, 3));
        add(view);
        add(note);
    }

    JComponent view() { return view; }

    @Override public void doLayout() {
        // A low window belongs to the content.
        note.setVisible(getHeight() >= JBUI.scale(200));
        int line = note.isVisible() ? note.getPreferredSize().height : 0;
        int wanted = view.getPreferredSize().height
                + (view.getHorizontalScrollBar().isVisible() ? view.getHorizontalScrollBar().getPreferredSize().height : 0);
        int height = Math.clamp(wanted, 0, Math.max(0, getHeight() - line));
        view.setBounds(0, 0, getWidth(), height);
        note.setBounds(0, height, getWidth(), line);
    }
}
