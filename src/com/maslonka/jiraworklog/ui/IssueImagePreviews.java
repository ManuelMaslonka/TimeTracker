package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.infrastructure.JiraImageAttachment;

import javax.swing.*;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueImagePreviews {
    private IssueImagePreviews() {}

    static void append(JTextPane document, List<JiraImageAttachment> images, IssueDetailLocation location, Runnable reload) {
        if (images.isEmpty()) return;
        IssueDocumentText.append(document, "\n\n" + text("issue.images") + "\n", null);
        var labels = images.stream().map(IssueInlineImage::create).toList();
        var gallery = new IssueImageGallery(location, images, labels);
        for (int i = 0; i < labels.size(); i++) {
            int index = i;
            var label = labels.get(index);
            IssueInlineImage.bind(label, () -> IssueImageViewer.open(gallery, index));
            IssueImageDeleteMenu.bind(label, images.get(index), location, reload);
            IssueDocumentText.appendComponent(document, label);
            IssueDocumentText.append(document, "\n", null);
        }
        IssueImagePreviewLoader.load(location, images, labels, document);
    }
}
