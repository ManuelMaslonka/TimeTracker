package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.AssignableUser;

import javax.swing.*;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class JiraAssigneeForm extends JPanel {
    private final JTextField query = new JTextField(22);
    private final DefaultListModel<AssignableUser> model = new DefaultListModel<>();
    private final JBList<AssignableUser> users = new JBList<>(model);
    private final JLabel notice = new JLabel(" ");
    private final JButton search = PluginButtons.button(text("search"));

    JiraAssigneeForm() {
        super(new BorderLayout(0, 6));
        query.getAccessibleContext().setAccessibleName(text("issue.detail.search.people"));
        query.putClientProperty("JTextField.placeholderText", text("issue.detail.search.people"));
        users.getAccessibleContext().setAccessibleName(text("issue.detail.assignee"));
        users.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var toolbar = new JPanel(new BorderLayout(6, 0));
        toolbar.add(query, BorderLayout.CENTER);
        toolbar.add(search, BorderLayout.EAST);
        var scroll = new JBScrollPane(users);
        scroll.setPreferredSize(JBUI.size(440, 230));
        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(notice, BorderLayout.SOUTH);
    }

    JTextField query() { return query; }
    DefaultListModel<AssignableUser> model() { return model; }
    JLabel notice() { return notice; }
    AssignableUser selected() { return users.getSelectedValue(); }

    ValidationInfo validateSelection() {
        return selected() == null ? new ValidationInfo(text("issue.detail.select.person"), users) : null;
    }

    void bind(JiraAssigneeSearch lookup) {
        search.addActionListener(_ -> lookup.load());
        JiraAssigneeSearchInput.bind(this, lookup);
    }
}
