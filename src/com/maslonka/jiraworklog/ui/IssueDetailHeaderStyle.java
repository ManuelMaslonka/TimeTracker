package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;
import javax.swing.JTextArea;
import java.awt.Font;

final class IssueDetailHeaderStyle {
    private IssueDetailHeaderStyle() {}

    static JTextArea title() {
        var area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(Look.TEXT);
        area.setFont(JBFont.regular().deriveFont(Font.BOLD, JBFont.regular().getSize2D() * 1.6f));
        area.setBorder(JBUI.Borders.empty(6));
        return area;
    }
}
