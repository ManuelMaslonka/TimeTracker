package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;
import com.maslonka.jiraworklog.infrastructure.JiraIssueQueries;

import javax.swing.ImageIcon;
import java.io.IOException;

final class IssueImageSource {
    private IssueImageSource() {}

    static ImageIcon load(JiraIssueQueries jira, JiraImageAttachment image, int width, int height)
            throws IOException, InterruptedException {
        try {
            var preview = IssueImageDecoder.decode(jira.imagePreview(image, width, height), width, height);
            if (preview != null) return preview;
        } catch (IOException _) {
            // Jira may expose the attachment without a generated thumbnail.
        }
        return IssueImageDecoder.decode(jira.imageContent(image), width, height);
    }
    static ImageIcon large(JiraIssueQueries jira, JiraImageAttachment image) throws IOException, InterruptedException {
        try {
            var original = IssueImageDecoder.decode(jira.imageContent(image), 2560, 1800);
            if (original != null) return original;
        } catch (IOException _) {
            // Jira may expose only the generated thumbnail.
        }
        return IssueImageDecoder.decode(jira.imagePreview(image, 1440, 1000), 1440, 1000);
    }
}
