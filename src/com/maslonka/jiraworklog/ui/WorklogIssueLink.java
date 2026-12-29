package com.maslonka.jiraworklog.ui;

import java.awt.Cursor;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogIssueLink {
    private WorklogIssueLink() {}

    static FlatButton create(String key, Runnable open) {
        var link = new FlatButton(key, null, FlatButtonUI.Kind.LINK);
        link.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        link.setFont(link.getFont().deriveFont(java.awt.Font.BOLD));
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        String description = text("issue.quick.open") + " " + key;
        link.setToolTipText(description);
        link.getAccessibleContext().setAccessibleName(description);
        link.addActionListener(_ -> open.run());
        return link;
    }
}
