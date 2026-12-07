package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.List;
import java.util.function.BiConsumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerLookup {
    private IssuePickerLookup() {}

    static void find(String site, String term, boolean assigned, BiConsumer<List<IssueMatch>, String> show) {
        List<IssueMatch> found = List.of();
        String message;
        try {
            var jira = JiraConnection.connect(site);
            if (jira == null) {
                throw new IOException(text("jira.api.token.is.missing"));
            }
            found = jira.findIssues(term);
            message = text(assigned ? "assigned.to.me" : "issues.found") + " " + found.size();
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return;
        } catch (IOException | RuntimeException _) {
            message = text("could.not.load.issues.check.your.jira.connection.or.search.query");
        }
        List<IssueMatch> loaded = found;
        String result = message;
        SwingUtilities.invokeLater(() -> show.accept(loaded, result));
    }

}
