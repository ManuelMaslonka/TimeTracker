package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Cursor;
import java.awt.font.TextAttribute;
import java.util.Map;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogIssueLink {
    private WorklogIssueLink() {}

    static JButton create(String key, Runnable open) {
        var link = PluginButtons.button(key);
        link.setContentAreaFilled(false);
        link.setBorder(BorderFactory.createEmptyBorder());
        link.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.setFont(link.getFont().deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        String description = text("issue.quick.open") + " " + key;
        link.setToolTipText(description);
        link.getAccessibleContext().setAccessibleName(description);
        link.addActionListener(_ -> open.run());
        return link;
    }
}
