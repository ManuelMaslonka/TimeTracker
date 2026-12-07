package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.time.format.DateTimeFormatter;

final class JiraResponse {
    private JiraResponse() {}

    static final String DISPLAY_NAME_FIELD = "displayName";
    static final String STARTED_FIELD = "started";
    static final String SECONDS_FIELD = "timeSpentSeconds";
    static final String FIELDS_FIELD = "fields";
    static final String SUMMARY_FIELD = "summary";
    static final String ISSUES_FIELD = "issues";
    static final String ACCOUNT_ID_FIELD = "accountId";
    static final String NEXT_PAGE_TOKEN_FIELD = "nextPageToken";
    static final Gson GSON = new Gson();
    static final DateTimeFormatter JIRA_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSZ");

    static boolean flag(JsonObject value, String key) {
        var flag = value.get(key);
        return flag != null && !flag.isJsonNull() && flag.getAsBoolean();
    }
    static String nextPageToken(JsonObject page) {
        var next = page.get(NEXT_PAGE_TOKEN_FIELD);
        return next == null || next.isJsonNull() ? null : next.getAsString();
    }

    static String fieldName(JsonObject fields, String field) {
        var value = fields.get(field);
        return value == null || value.isJsonNull() ? "" : value.getAsJsonObject().get("name").getAsString();
    }
}
