package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.ui.IssueDocumentText.append;

final class IssueConnectionLink {
    private IssueConnectionLink() {}

    static void add(JTextPane document, String label, IssueReference reference, SimpleAttributeSet muted, Consumer<IssueReference> navigate) {
        append(document, label + "  ", muted);
        var link = PluginButtons.button(reference.key());
        link.setContentAreaFilled(false);
        link.setBorder(JBUI.Borders.empty(2, 4));
        link.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        link.setToolTipText(reference.summary());
        link.getAccessibleContext().setAccessibleName(label + " · " + reference.key() + " · " + reference.summary());
        link.addActionListener(_ -> navigate.accept(reference));
        IssueDocumentText.appendComponent(document, link);
        append(document, reference.summary().isBlank() ? "\n" : "  " + reference.summary() + "\n", null);
    }

}
