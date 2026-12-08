package com.maslonka.jiraworklog.infrastructure;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

final class JiraAttachmentThumbnail {
    private static final int MAX_BYTES = 20 * 1024 * 1024;

    private JiraAttachmentThumbnail() {}

    static byte[] read(HttpClient client, String site, String auth, String id, int width, int height) throws IOException, InterruptedException {
        return read(client, site, auth, "thumbnail", id,
                "&fallbackToDefault=false&width=" + width + "&height=" + height);
    }

    static byte[] original(HttpClient client, String site, String auth, String id) throws IOException, InterruptedException {
        return read(client, site, auth, "content", id, "");
    }

    private static byte[] read(HttpClient client, String site, String auth, String endpoint, String id, String options)
            throws IOException, InterruptedException {
        if (!id.matches("[0-9]+")) throw new IllegalArgumentException("Invalid attachment ID");
        var url = URI.create(site + "/rest/api/3/attachment/" + endpoint + "/" + id + "?redirect=false" + options);
        var request = HttpRequest.newBuilder(url).timeout(Duration.ofSeconds(10))
                .header("Accept", "*/*").header("Authorization", "Basic " + auth).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            if (response.statusCode() != 200) throw new JiraHttpFailure(response.statusCode());
            var bytes = body.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES) throw new IOException("Image preview is too large");
            return bytes;
        }
    }
}
