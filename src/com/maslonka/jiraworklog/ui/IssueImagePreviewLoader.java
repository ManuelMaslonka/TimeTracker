package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;

import javax.swing.*;
import java.io.IOException;
import java.util.List;

final class IssueImagePreviewLoader {
    private IssueImagePreviewLoader() {}

    static void load(IssueDetailLocation location, List<JiraImageAttachment> images, List<JLabel> labels, JTextPane document) {
        var pending = new SwingWorker<Void, Preview>() {
            @Override protected Void doInBackground() throws InterruptedException {
                if (location.disconnected()) return null;
                var jira = JiraConnection.connect(location.site());
                if (jira == null) return null;
                var queries = jira.issues();
                for (int i = 0; i < images.size() && !isCancelled(); i++) {
                    try {
                        var icon = IssueImageSource.load(queries, images.get(i), 480, 320);
                        if (icon != null) publish(new Preview(labels.get(i), icon));
                    } catch (IOException _) {
                        // The filename remains available if Jira cannot provide a preview.
                    }
                }
                return null;
            }

            @Override protected void process(List<Preview> previews) {
                if (!isCancelled()) previews.forEach(Preview::show);
            }
        };
        document.putClientProperty("jira.image.preview.worker", pending);
        pending.execute();
    }

    static void cancel(JTextPane document) {
        if (document.getClientProperty("jira.image.preview.worker") instanceof SwingWorker<?, ?> pending) pending.cancel(true);
        document.putClientProperty("jira.image.preview.worker", null);
    }

    private record Preview(JLabel label, Icon icon) {
        void show() {
            label.setText(null);
            label.setIcon(icon);
        }
    }
}
