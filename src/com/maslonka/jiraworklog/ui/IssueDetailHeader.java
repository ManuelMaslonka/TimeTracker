package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.DashboardIssue;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailHeader extends JPanel {
    final IssueDetailNavBar navigation = new IssueDetailNavBar();
    final JButton status = PluginButtons.button(text("dashboard.change.status"), com.intellij.icons.AllIcons.Actions.ListChanges);
    final IssueSprintControl sprint = new IssueSprintControl();
    final JButton assign = PluginButtons.button(text("issue.detail.assign"), com.intellij.icons.AllIcons.General.User);
    private final JTextArea title = IssueDetailHeaderStyle.title();
    private final JBLabel assignee = new JBLabel();
    private final JBLabel statusLabel = new JBLabel();
    private final JBLabel version = new JBLabel();

    IssueDetailHeader() {
        super(new BorderLayout());
        setOpaque(false);
        IssueDetailHeaderStyle.labels(assignee, statusLabel);
        var meta = new JPanel(new CommandRow());
        meta.setOpaque(false);
        for (var item : new JComponent[]{statusLabel, status, assignee, assign, sprint, version}) meta.add(item);
        add(navigation, BorderLayout.NORTH);
        add(title, BorderLayout.CENTER);
        add(meta, BorderLayout.SOUTH);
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
        statusLabel.setForeground(IssueDetailHeaderStyle.statusColor(issue.statusCategory()));
        assignee.setText(issue.assignee().isBlank() ? text("issue.detail.unassigned") : issue.assignee());
        version.setText(issue.fixVersions());
        version.setToolTipText(text("issue.detail.fix.versions"));
        assign.setEnabled(true);
        status.setEnabled(true);
    }
}
