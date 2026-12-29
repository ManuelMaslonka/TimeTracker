package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Font;

final class IssueDetailHeaderStyle {
    private IssueDetailHeaderStyle() {}

    static JTextArea title() {
        var area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(JBFont.h3().asBold());
        area.setBorder(JBUI.Borders.empty(4, 0));
        return area;
    }

    static void labels(JBLabel assignee, JBLabel status) {
        assignee.putClientProperty("html.disable", true);
        assignee.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        status.putClientProperty("html.disable", true);
        status.setBorder(JBUI.Borders.empty(2, 5));
        status.setFont(status.getFont().deriveFont(Font.BOLD));
    }

    static Color statusColor(String category) {
        return switch (category) {
            case "done" -> new JBColor(0x176B43, 0x7AC59A);
            case "indeterminate" -> new JBColor(0x2159AB, 0x87B2FF);
            default -> JBColor.namedColor("Label.infoForeground", JBColor.GRAY);
        };
    }
}
