package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailFooter extends JPanel {
    final JButton copy = PluginButtons.button(text("issue.detail.copy"));
    final JButton copyCommit = PluginButtons.button(text("issue.detail.copy.commit"));
    final JButton browse = PluginButtons.button(text("dashboard.open"));
    final IssueWatchButton watch = new IssueWatchButton();
    final JBLabel notice = new JBLabel();

    IssueDetailFooter() {
        super(new BorderLayout());
        setOpaque(false);
        var actions = new JPanel(new CommandRow());
        actions.setOpaque(false);
        actions.add(copy);
        actions.add(copyCommit);
        actions.add(browse);
        actions.add(watch);
        add(actions, BorderLayout.CENTER);
        notice.setBorder(JBUI.Borders.empty(0, 4, 2, 4));
        add(notice, BorderLayout.SOUTH);
    }

    void loading() {
        notice.setText(text("issue.detail.loading"));
        copy.setEnabled(false);
        copyCommit.setEnabled(false);
        watch.showState(null);
    }

    void ready() {
        notice.setText("");
        copy.setEnabled(true);
        copyCommit.setEnabled(true);
        browse.setEnabled(true);
    }
}
