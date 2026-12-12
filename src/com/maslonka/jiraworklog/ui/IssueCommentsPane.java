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
        var order = CommentSort.control(newest -> render(issue, newest));
        var panel = new JPanel(new BorderLayout());
        var commands = new JPanel(new CommandRow());
        commands.add(order);
        commands.add(comment);
        panel.add(commands, BorderLayout.NORTH);
        panel.add(IssueTextScroll.create(this), BorderLayout.CENTER);
        return panel;
    }

    void render(IssueDetails issue, boolean newest) {
        IssueCommentsText.render(this, separators, CommentSort.order(issue.comments(), newest));
        setCaretPosition(0);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        paintSeparators(graphics);
    }
    private void paintSeparators(Graphics graphics) {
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
