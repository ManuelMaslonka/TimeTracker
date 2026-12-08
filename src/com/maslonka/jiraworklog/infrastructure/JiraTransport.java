package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;

interface JiraTransport {
    JsonElement request(String method, String path, String body) throws IOException, InterruptedException;

    default byte[] thumbnail(String id, int width, int height) throws IOException, InterruptedException {
        throw new IOException("Image previews unavailable");
    }

    default byte[] attachmentContent(String id) throws IOException, InterruptedException {
        throw new IOException("Image content unavailable");
    }

    default void upload(String path, java.nio.file.Path file) throws IOException, InterruptedException {
        throw new IOException("Attachment upload unavailable");
    }

    default JsonObject readObject(String path) throws IOException, InterruptedException {
        return request("GET", path, null).getAsJsonObject();
    }
}
