package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraSprintAssignment;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueSprintControl extends JPanel {
    final JButton change = PluginButtons.button(text("issue.sprint.change").replace("…", "") + " ▾");
    private final JLabel current = new JLabel();

    IssueSprintControl() {
        super(new CommandRow());
        setOpaque(false);
        var label = new JLabel(text("issue.sprint.label"));
        label.setForeground(Look.MUTED);
        add(label);
        current.putClientProperty("html.disable", true);
        current.setFont(current.getFont().deriveFont(java.awt.Font.BOLD));
        add(current);
        add(change);
        setVisible(false);
    }

    private transient JiraSprintAssignment assignment;

    JiraSprintAssignment assignment() { return assignment; }

    void showCurrent(JiraSprintAssignment assignment) {
        setVisible(true);
        this.assignment = assignment;
        var value = assignment == null ? text("issue.sprint.unavailable")
                : assignment.id() == null ? text("issue.sprint.backlog") : assignment.name();
        current.setText(value);
    }
}
