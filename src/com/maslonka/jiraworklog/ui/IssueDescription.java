package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBFont;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.util.List;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import static com.maslonka.jiraworklog.ui.IssueDocumentText.append;

final class IssueDescription {
    private IssueDescription() {}

    static void render(JTextPane document, IssueDetails issue, List<IssueReference> epicChildren,
                       Consumer<IssueReference> navigate, IssueDetailLocation location, Runnable reload) {
        document.setText("");
        var heading = new SimpleAttributeSet();
        StyleConstants.setBold(heading, true);
        StyleConstants.setFontSize(heading, JBFont.h2().getSize());
        var author = new SimpleAttributeSet();
        StyleConstants.setBold(author, true);
        var muted = new SimpleAttributeSet();
        StyleConstants.setForeground(muted, JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        append(document, text("issue.detail.description") + "\n\n", heading);
        IssueDocumentBody.appendBody(document, issue.description().isBlank() ? text("issue.detail.no.description") : issue.description(), author);
        IssueImagePreviews.append(document, issue.images(), location, reload);
        String fields = IssueClipboardText.issueFields(issue).strip();
        if (!fields.isBlank()) {
            append(document, "\n\n" + text("issue.detail.fields") + "\n\n", heading);
            for (String line : fields.split("\n")) {
                int separator = line.indexOf(": ");
                if (separator > 0) {
                    append(document, line.substring(0, separator + 2), muted);
                    append(document, line.substring(separator + 2) + "\n", null);
                } else {
                    append(document, line + "\n", null);
                }
            }
        }
        IssueConnectionsText.render(document, issue, heading, muted, epicChildren, navigate);
        IssueDocumentText.applySpacing(document);
    }

}
