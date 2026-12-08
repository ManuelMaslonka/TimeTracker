package com.maslonka.jiraworklog.infrastructure;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

final class JiraImageUpload {
    private JiraImageUpload() {}

    static void send(HttpClient client, String site, String auth, String path, Path file)
            throws IOException, InterruptedException {
        String mime = Files.probeContentType(file);
        if (!Files.isRegularFile(file) || mime == null || !mime.startsWith("image/")) {
            throw new IOException("Expected an image file");
        }
        String boundary = UUID.randomUUID().toString();
        String filename = file.getFileName().toString().replaceAll("[\\p{Cntrl}\"\\\\]", "_");
        String prefix = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                + filename + "\"\r\nContent-Type: " + mime + "\r\n\r\n";
        var body = HttpRequest.BodyPublishers.concat(HttpRequest.BodyPublishers.ofString(prefix),
                HttpRequest.BodyPublishers.ofFile(file),
                HttpRequest.BodyPublishers.ofString("\r\n--" + boundary + "--\r\n"));
        var request = HttpRequest.newBuilder(URI.create(site + "/rest/api/3" + path))
                .timeout(Duration.ofMinutes(2)).header("Authorization", "Basic " + auth)
                .header("X-Atlassian-Token", "no-check")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary).POST(body).build();
        JiraHttpFailure.check(client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
    }
}
