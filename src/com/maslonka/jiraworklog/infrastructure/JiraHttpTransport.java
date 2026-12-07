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

final class JiraHttpTransport {
    private JiraHttpTransport() {}

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final Gson GSON = new Gson();

    static JiraTransport connect(String url, String email, String token) {
        String base = JiraSite.site(url);
        String auth = Base64.getEncoder().encodeToString((email + ":" + token).getBytes(StandardCharsets.UTF_8));
        return (method, path, body) -> {
            var request = HttpRequest.newBuilder(URI.create(base + "/rest/api/3" + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "application/json")
                    .header("Authorization", "Basic " + auth);
            if (body == null) {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                request.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
            }
            var response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new JiraHttpFailure(response.statusCode());
            }
            return response.statusCode() == 204 ? null : GSON.fromJson(response.body(), JsonElement.class);
        };
    }
}
