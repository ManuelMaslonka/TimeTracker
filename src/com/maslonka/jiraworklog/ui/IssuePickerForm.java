package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.BorderLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerForm extends JPanel {
    final JTextField query;
    final IssuePickerResults results = new IssuePickerResults();
    final JBLabel status = new JBLabel(text("loading.assigned.issues"));
    final JButton pin = PluginButtons.button(text("issue.shortcuts.pin"));
    private final JButton search = PluginButtons.button(text("search"));

    IssuePickerForm(String initialQuery) {
        super(new BorderLayout(0, 8));
        query = new JTextField(initialQuery, 32);
        query.putClientProperty("JTextField.placeholderText", text("issue.search.placeholder"));
        query.getAccessibleContext().setAccessibleName(text("issue.search.placeholder"));
        var searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(query, BorderLayout.CENTER);
        var commands = new JPanel(new CommandRow());
        commands.add(search);
        commands.add(pin);
        searchBar.add(commands, BorderLayout.EAST);
        add(searchBar, BorderLayout.NORTH);
        add(new JBScrollPane(results), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    void bind(IssuePickerSearch loader) {
        search.addActionListener(_ -> loader.load(query.getText()));
        query.addActionListener(_ -> loader.load(query.getText()));
    }
}
