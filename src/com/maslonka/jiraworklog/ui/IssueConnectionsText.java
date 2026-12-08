package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueDetails;
import com.maslonka.jiraworklog.infrastructure.JiraIssueData.IssueReference;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import java.util.List;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import static com.maslonka.jiraworklog.ui.IssueDocumentText.append;

final class IssueConnectionsText {
    private IssueConnectionsText() {}

    static void render(JTextPane document, IssueDetails issue, SimpleAttributeSet heading, SimpleAttributeSet muted,
                       List<IssueReference> epicChildren, Consumer<IssueReference> navigate) {
        var related = issue.connections();
        append(document, "\n" + text("issue.connections.title") + "\n\n", heading);
        if (related.parent() != null) {
            IssueConnectionLink.add(document, text(related.parentIsEpic() ? "issue.connections.epic" : "issue.connections.parent"),
                    related.parent(), muted, navigate);
        }
        for (var link : related.links()) {
            String label = link.relationship().isBlank() ? text("issue.connections.linked") : link.relationship();
            IssueConnectionLink.add(document, label, link.issue(), muted, navigate);
        }
        for (var subtask : related.subtasks()) {
            IssueConnectionLink.add(document, text("issue.connections.subtask"), subtask, muted, navigate);
        }
        if (related.epic()) {
            append(document, "\n" + text("issue.connections.children") + "\n", heading);
            if (epicChildren == null) append(document, text("issue.connections.unavailable") + "\n", muted);
            else if (epicChildren.isEmpty()) append(document, text("issue.connections.empty") + "\n", muted);
            else {
                IssueDocumentText.appendComponent(document, IssueEpicChildrenTable.create(epicChildren, navigate));
                append(document, "\n", null);
            }
        } else if (related.parent() == null && related.links().isEmpty() && related.subtasks().isEmpty()) {
            append(document, text("issue.connections.empty") + "\n", muted);
        }
    }

}
