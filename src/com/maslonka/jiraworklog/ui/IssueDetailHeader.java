package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailHeader extends JPanel {
    final IssueDetailNavBar navigation = new IssueDetailNavBar();
    final JButton status = PluginButtons.button(text("dashboard.change.status") + " ▾");
    final IssueSprintControl sprint = new IssueSprintControl();
    final JButton assign = PluginButtons.button(text("issue.detail.assign"));
    private final JTextArea title = IssueDetailHeaderStyle.title();
    private final JBLabel assignee = new JBLabel();
    private final Look.Pill statusLabel = new Look.Pill();
    private final JBLabel version = new JBLabel();

    IssueDetailHeader() {
        super(new BorderLayout());
        setOpaque(false);
        assignee.putClientProperty("html.disable", true);
        assignee.setForeground(Look.MUTED);
        version.setForeground(Look.MUTED);
        var meta = new JPanel(new CommandRow());
        meta.setOpaque(false);
        for (var item : new JComponent[]{statusLabel, status, assignee, assign, version}) meta.add(item);
        add(navigation, BorderLayout.NORTH);
        add(title, BorderLayout.CENTER);
        var rows = new JPanel(new BorderLayout());
        rows.setOpaque(false);
        rows.add(meta, BorderLayout.NORTH);
        rows.add(sprint, BorderLayout.SOUTH);
        add(rows, BorderLayout.SOUTH);
    }

    void loading(DashboardIssue issue) {
        navigation.key.setText(issue.key());
        title.setText(issue.summary());
        sprint.setVisible(false);
        assignee.setText("");
        statusLabel.setText("");
        version.setText("");
    }

    void show(IssueDetails issue) {
        navigation.key.setText(issue.key());
        title.setText(issue.summary());
        statusLabel.setText(issue.status());
        statusLabel.category(issue.statusCategory());
        assignee.setText(issue.assignee().isBlank() ? text("issue.detail.unassigned") : issue.assignee());
        version.setText(issue.fixVersions());
        version.setToolTipText(text("issue.detail.fix.versions"));
        assign.setEnabled(true);
        status.setEnabled(true);
    }
}
