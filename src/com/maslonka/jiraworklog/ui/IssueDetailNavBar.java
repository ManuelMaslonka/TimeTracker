package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailNavBar extends JPanel {
    final JBLabel key = new JBLabel();
    final JButton back = PluginButtons.button(text("issue.connections.back"), com.intellij.icons.AllIcons.Actions.Back);
    final JButton close = PluginButtons.compact(com.intellij.icons.AllIcons.Actions.Close, text("issue.detail.close"));
    final JButton returnToTimesheet = PluginButtons.button(text("issue.detail.back.to.timesheet"), com.intellij.icons.AllIcons.Actions.Back);

    private final JPanel navigation = new JPanel(new CommandRow());

    IssueDetailNavBar() {
        super(new BorderLayout());
        setOpaque(false);
        key.setFont(key.getFont().deriveFont(java.awt.Font.BOLD));
        key.setForeground(JBColor.namedColor("Link.activeForeground", new JBColor(0x1750AB, 0x7AA7FA)));
        back.setVisible(false);
        returnToTimesheet.setVisible(false);
        navigation.setOpaque(false);
        navigation.add(returnToTimesheet);
        navigation.add(back);
        navigation.add(key);
        add(navigation, BorderLayout.CENTER);

    }

    void addIssueActions(JButton... actions) {
        for (var action : actions) navigation.add(action);
        navigation.add(close);
    }

    void onReturnToTimesheet(Runnable action) {
        IssueButtonAction.replace(returnToTimesheet, action);
        returnToTimesheet.setVisible(true);
    }
}
