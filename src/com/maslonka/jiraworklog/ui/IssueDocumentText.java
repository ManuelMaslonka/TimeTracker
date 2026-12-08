package com.maslonka.jiraworklog.ui;

import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;

import com.intellij.util.ui.JBUI;
import javax.swing.JComponent;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyleConstants;


final class IssueDocumentText {
    private IssueDocumentText() {}

    static void append(JTextPane pane, String body, SimpleAttributeSet attributes) {
        var content = pane.getStyledDocument();
        try {
            content.insertString(content.getLength(), body, attributes);
        } catch (BadLocationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static void appendComponent(JTextPane pane, JComponent component) {
        var attributes = new SimpleAttributeSet();
        StyleConstants.setComponent(attributes, component);
        append(pane, " ", attributes);
    }

    static void applySpacing(JTextPane pane) {
        var spacing = new SimpleAttributeSet();
        float lineHeight = (float) pane.getFontMetrics(pane.getFont()).getHeight();
        StyleConstants.setLineSpacing(spacing, (float) JBUI.scale(3) / lineHeight);
        pane.getStyledDocument().setParagraphAttributes(0, pane.getDocument().getLength(), spacing, false);
    }

}
