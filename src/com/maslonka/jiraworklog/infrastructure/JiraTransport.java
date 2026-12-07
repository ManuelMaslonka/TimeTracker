package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;

interface JiraTransport {
    JsonElement request(String method, String path, String body) throws IOException, InterruptedException;

    default JsonObject readObject(String path) throws IOException, InterruptedException {
        return request("GET", path, null).getAsJsonObject();
    }
}
