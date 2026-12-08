package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.JBFont;
import javax.swing.JEditorPane;
import javax.swing.JTextPane;
import java.awt.Font;

final class IssueTextScroll {
    private IssueTextScroll() {}

    static JBScrollPane create(JTextPane pane) {
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.setFont(JBFont.regular().deriveFont(Font.PLAIN));
        pane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        pane.setBorder(JBUI.Borders.empty(8));
        var scroll = new JBScrollPane(pane);
        scroll.setBorder(JBUI.Borders.empty());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }
}
