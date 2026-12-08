package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.maslonka.jiraworklog.infrastructure.JiraIssueFields.value;

public record JiraImageAttachment(String id, String filename) {
    static List<JiraImageAttachment> read(JsonObject fields) {
        if (!(fields.get("attachment") instanceof JsonArray attachments)) return List.of();
        var images = new ArrayList<JiraImageAttachment>();
        for (var item : attachments) {
            if (!(item instanceof JsonObject attachment)) continue;
            String mime = value(attachment, "mimeType").toLowerCase(Locale.ROOT);
            String filename = value(attachment, "filename");
            String id = value(attachment, "id");
            if (mime.startsWith("image/") && !filename.isBlank() && id.matches("[0-9]+")) {
                images.add(new JiraImageAttachment(id, filename));
            }
        }
        return List.copyOf(images);
    }
}
