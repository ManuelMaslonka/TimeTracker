package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraIssuesFooter extends JPanel {
    private final JButton next = PluginButtons.button(text("dashboard.more"));
    private final JBLabel status = new JBLabel(" ");

    JiraIssuesFooter(Runnable loadNext) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(JBUI.Borders.empty(6, 10));
        status.setForeground(Look.MUTED);
        add(status, BorderLayout.CENTER);
        add(next, BorderLayout.EAST);
        next.setVisible(false);
        next.addActionListener(_ -> loadNext.run());
    }

    void clear() { setVisible(true); next.setVisible(false); status.setVisible(true); }
    void message(String message) { setVisible(true); status.setText(message); }
    void loading() {
        next.setEnabled(false);
        status.setVisible(true);
        message(text("searching.jira.issues"));
    }

    void page(boolean empty, boolean showFilterHint) {
        String hint = showFilterHint ? text("dashboard.filter.page") : "";
        message(empty ? text("dashboard.empty") : hint);
        status.setVisible(empty || showFilterHint);
    }

    void next(boolean available) {
        next.setVisible(available);
        setVisible(available || status.isVisible());
        next.setEnabled(available);
    }
}
