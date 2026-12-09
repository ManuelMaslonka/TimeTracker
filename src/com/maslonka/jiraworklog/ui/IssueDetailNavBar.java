package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailNavBar extends JPanel {
    final JBLabel key = new JBLabel();
    final JButton back = PluginButtons.button("‹ " + text("issue.connections.back"));
    final JButton close = PluginButtons.button("×");
    final JButton returnToTimesheet = PluginButtons.button(text("issue.detail.back.to.timesheet"));

    IssueDetailNavBar() {
        super(new BorderLayout());
        setOpaque(false);
        key.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        close.setToolTipText(text("issue.detail.close"));
        close.getAccessibleContext().setAccessibleName(text("issue.detail.close"));
        back.setVisible(false);
        returnToTimesheet.setVisible(false);
        var navigation = new JPanel(new CommandRow());
        navigation.setOpaque(false);
        navigation.add(returnToTimesheet);
        navigation.add(back);
        navigation.add(key);
        add(navigation, BorderLayout.CENTER);
        add(close, BorderLayout.EAST);
    }

    void onReturnToTimesheet(Runnable action) {
        IssueButtonAction.replace(returnToTimesheet, action);
        returnToTimesheet.setVisible(true);
    }
}
