package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Path;

import static com.maslonka.jiraworklog.infrastructure.JiraPaths.issueResource;

public final class JiraDescriptionRequests {
    private final JiraTransport transport;

    JiraDescriptionRequests(JiraTransport transport) { this.transport = transport; }

    public JsonElement read(String key) throws IOException, InterruptedException {
        var fields = transport.readObject(issueResource(key) + "?fields=description").getAsJsonObject("fields");
        return fields.has("description") ? fields.get("description") : JsonNull.INSTANCE;
    }

    public boolean update(String key, JsonElement original, JsonElement description) throws IOException, InterruptedException {
        if (!original.equals(read(key))) return false;
        var fields = new JsonObject();
        fields.add("description", description);
        var body = new JsonObject();
        body.add("fields", fields);
        transport.request("PUT", issueResource(key), body.toString());
        return true;
    }

    public void addImage(String key, Path file) throws IOException, InterruptedException {
        transport.upload(issueResource(key) + "/attachments", file);
    }
    public void deleteImage(JiraImageAttachment image) throws IOException, InterruptedException {
        if (!image.id().matches("[0-9]+")) throw new IllegalArgumentException("Invalid attachment ID");
        transport.request("DELETE", "/attachment/" + image.id(), null);
    }
}
