package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

final class JiraHttpTransport implements JiraTransport {
    private final String base;
    private final String auth;
    private JiraHttpTransport(String base, String auth) {
        this.base = base;
        this.auth = auth;
    }

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final Gson GSON = new Gson();

    static JiraTransport connect(String url, String email, String token) {
        String base = JiraSite.site(url);
        String auth = Base64.getEncoder().encodeToString((email + ":" + token).getBytes(StandardCharsets.UTF_8));
        return new JiraHttpTransport(base, auth);
    }

    @Override public JsonElement request(String method, String path, String body) throws java.io.IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create(base + (path.startsWith(JiraSprintRequests.AGILE) ? path : "/rest/api/3" + path)))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("Authorization", "Basic " + auth);
        if (body != null) request.header("Content-Type", "application/json");
        request.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        var response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
        JiraHttpFailure.check(response.statusCode());
        return response.statusCode() == 204 ? null : GSON.fromJson(response.body(), JsonElement.class);
    }

    @Override public byte[] thumbnail(String id, int width, int height) throws java.io.IOException, InterruptedException {
        return JiraAttachmentThumbnail.read(HTTP, base, auth, id, width, height);
    }
    @Override public void upload(String path, java.nio.file.Path file) throws java.io.IOException, InterruptedException {
        JiraImageUpload.send(HTTP, base, auth, path, file);
    }
    @Override public byte[] attachmentContent(String id) throws java.io.IOException, InterruptedException {
        return JiraAttachmentThumbnail.original(HTTP, base, auth, id);
    }
}
