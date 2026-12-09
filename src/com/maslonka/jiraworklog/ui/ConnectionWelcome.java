package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;

final class ConnectionWelcome extends JPanel {
    private final JBLabel instructions = new JBLabel("", SwingConstants.CENTER);
    private final JButton connect = PluginButtons.button(text("connect.to.jira"));

    ConnectionWelcome(Runnable openConnection) {
        super(new GridBagLayout());
        JBLabel title = new JBLabel(text("connect.to.jira.cloud"), SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 3));
        instructions.setBorder(JBUI.Borders.empty(8, 8, 4, 8));
        connect.addActionListener(event -> openConnection.run());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(connect);
        JPanel content = new JPanel(new BorderLayout());
        content.add(title, BorderLayout.NORTH);
        content.add(instructions, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        add(content);
    }

    void explain(String message) {
        instructions.setText(message);
    }

    void setBusy(boolean busy) {
        connect.setEnabled(!busy);
    }
}
