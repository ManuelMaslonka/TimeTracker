package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.BorderLayout;
import com.intellij.ui.JBColor;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.text.BadLocationException;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueCommentsPane extends JTextPane {
    final List<Integer> separators = new ArrayList<>();

    IssueCommentsPane() { getAccessibleContext().setAccessibleName(text("issue.detail.comments")); }

    JPanel panel(IssueDetails issue, JButton comment) {
        IssueCommentsText.render(this, separators, issue);
        var panel = new JPanel(new BorderLayout());
        var commands = new JPanel(new CommandRow());
        commands.add(comment);
        panel.add(commands, BorderLayout.NORTH);
        panel.add(IssueTextScroll.create(this), BorderLayout.CENTER);
        return panel;
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.setColor(JBColor.border());
        for (int offset : separators) {
            try {
                var position = modelToView2D(offset);
                if (position != null) {
                    int y = (int) position.getCenterY();
                    graphics.drawLine(getInsets().left, y, getWidth() - getInsets().right - 1, y);
                }
            } catch (BadLocationException ex) {
                throw new IllegalStateException(ex);
            }
        }
    }
}
