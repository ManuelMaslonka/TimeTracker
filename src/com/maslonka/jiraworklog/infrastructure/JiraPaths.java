package com.maslonka.jiraworklog.infrastructure;

import com.maslonka.jiraworklog.domain.WorklogReport;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.SUMMARY_FIELD;
import static com.maslonka.jiraworklog.infrastructure.JiraResponse.NEXT_PAGE_TOKEN_FIELD;

final class JiraPaths {
    private JiraPaths() {}

    private static final String ISSUE_RESOURCE = "/issue/";

    static String issueResource(String key) {
        WorklogReport.validateIssueKey(key);
        return ISSUE_RESOURCE + key;
    }
    static String issuePath(String key) {
        return issueResource(key) + "/worklog";
    }

    static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    static String searchPath(String jql, int maxResults, String token) {
        return searchPath(jql, maxResults, token, SUMMARY_FIELD);
    }

    static String searchPath(String jql, int maxResults, String token, String fields) {
        String path = "/search/jql?fields=" + fields + "&maxResults=" + maxResults + "&jql=" + encode(jql);
        return token == null ? path : path + "&" + NEXT_PAGE_TOKEN_FIELD + "=" + encode(token);
    }
}
