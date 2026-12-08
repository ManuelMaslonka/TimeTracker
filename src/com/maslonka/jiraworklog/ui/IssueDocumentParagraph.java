package com.maslonka.jiraworklog.ui;

import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;

import com.intellij.util.ui.JBUI;
import javax.swing.text.StyleConstants;


final class IssueDocumentParagraph {
    private IssueDocumentParagraph() {}
    private static final java.util.regex.Pattern LIST_ITEM = java.util.regex.Pattern.compile("^(?:•|\\d+\\.) .+");

    static void apply(JTextPane pane, String content, int start) {
        var paragraph = new SimpleAttributeSet();
        if (LIST_ITEM.matcher(content).matches()) {
            StyleConstants.setLeftIndent(paragraph, (float) JBUI.scale(21));
            StyleConstants.setFirstLineIndent(paragraph, (float) -JBUI.scale(14));
            StyleConstants.setSpaceBelow(paragraph, (float) JBUI.scale(4));
        } else if (!content.isBlank()) {
            StyleConstants.setSpaceBelow(paragraph, (float) JBUI.scale(5));
        }
        pane.getStyledDocument().setParagraphAttributes(start, 1, paragraph, false);
    }
}
