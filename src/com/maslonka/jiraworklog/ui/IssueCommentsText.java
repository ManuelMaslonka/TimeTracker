package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueComment;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueCommentsText {
    private IssueCommentsText() {}

    static void render(JTextPane comments, List<Integer> commentSeparators, List<IssueComment> commentsInOrder) {
        commentSeparators.clear();
        comments.setText("");
        var author = new SimpleAttributeSet();
        StyleConstants.setBold(author, true);
        var muted = new SimpleAttributeSet();
        StyleConstants.setForeground(muted, JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        if (commentsInOrder.isEmpty()) IssueDocumentText.append(comments, text("issue.detail.no.comments"), muted);
        boolean previous = false;
        for (var comment : commentsInOrder) {
            if (previous) {
                commentSeparators.add(comments.getDocument().getLength());
                IssueDocumentText.append(comments, "\n", null);
            }
            previous = true;
            IssueDocumentText.append(comments, comment.author(), author);
            if (!comment.created().isBlank()) {
                var locale = com.maslonka.jiraworklog.i18n.Texts.locale();
                IssueDocumentText.append(comments, "   " + IssueTimestamp.format(comment.created(), locale), muted);
            }
            IssueDocumentText.append(comments, "\n", null);
            IssueDocumentBody.appendBody(comments, comment.body(), author);
            IssueDocumentText.append(comments, "\n\n", null);
        }
        IssueDocumentText.applySpacing(comments);
    }
}
