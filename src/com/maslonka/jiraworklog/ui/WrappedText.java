package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBFont;

import javax.swing.JTextArea;

/** Plain text that takes as many lines as it needs. */
final class WrappedText extends JTextArea {
    WrappedText(String text) {
        super(text);
        setEditable(false);
        setFocusable(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(false);
        setBorder(null);
        setFont(JBFont.label());
        setForeground(Look.TEXT);
    }
}
