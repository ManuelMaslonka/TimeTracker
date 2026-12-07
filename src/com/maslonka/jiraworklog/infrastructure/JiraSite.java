package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;
import java.net.URI;
import java.util.Set;

final class JiraSite {
    private JiraSite() {}

    static String site(String value) {
        URI uri = URI.create(value.strip());
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null
                || !host.toLowerCase(java.util.Locale.ROOT).endsWith(".atlassian.net")
                || uri.getRawUserInfo() != null || uri.getPort() != -1 || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !Set.of("", "/").contains(uri.getRawPath())) {
            throw new IllegalArgumentException(text("enter.a.jira.cloud.url.such.as.https.company.atlassian.net"));
        }
        return "https://" + host.toLowerCase(java.util.Locale.ROOT);
    }
}
