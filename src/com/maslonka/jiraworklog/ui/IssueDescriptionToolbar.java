package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import java.awt.BorderLayout;

import static java.awt.Font.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDescriptionToolbar {
    private IssueDescriptionToolbar() {}

    static JPanel create(JTextArea editor) {
        var panel = new JPanel(new BorderLayout());
        var tools = new JPanel(new CommandRow());
        add(tools, "issue.style.bold", new DescriptionStyleIcon("B", BOLD), () -> wrap(editor, "**"));
        add(tools, "issue.style.italic", new DescriptionStyleIcon("I", ITALIC), () -> wrap(editor, "*"));
        add(tools, "issue.style.code", new DescriptionStyleIcon("‹›", PLAIN), () -> wrap(editor, "`"));
        add(tools, "issue.style.heading", new DescriptionStyleIcon("H", BOLD), () -> prefix(editor, "# "));
        add(tools, "issue.style.quote", new DescriptionStyleIcon("❝", PLAIN), () -> prefix(editor, "> "));
        panel.add(tools, BorderLayout.NORTH);
        panel.add(new JLabel(text("issue.description.text.hint")), BorderLayout.SOUTH);
        return panel;
    }

    private static void add(JPanel tools, String label, Icon icon, Runnable apply) {
        var button = PluginButtons.button(text(label), icon);
        button.addActionListener(_ -> apply.run());
        tools.add(button);
    }

    private static void wrap(JTextArea editor, String marker) {
        int start = editor.getSelectionStart();
        String selected = editor.getSelectedText();
        editor.replaceSelection(marker + (selected == null ? "" : selected) + marker);
        int contentStart = start + marker.length();
        editor.select(contentStart, contentStart + (selected == null ? 0 : selected.length()));
        editor.requestFocusInWindow();
    }

    private static void prefix(JTextArea editor, String prefix) {
        try {
            editor.insert(prefix, editor.getLineStartOffset(editor.getLineOfOffset(editor.getSelectionStart())));
            editor.requestFocusInWindow();
        } catch (BadLocationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
