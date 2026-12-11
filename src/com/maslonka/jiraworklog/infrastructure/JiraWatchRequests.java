package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.IOException;

final class JiraWatchRequests {
    private JiraWatchRequests() {}

    static Boolean state(JsonObject fields) {
        for (String name : java.util.List.of("watches", "watcher")) {
            if (fields.get(name) instanceof JsonObject watches
                    && watches.get("isWatching") instanceof JsonPrimitive flag && flag.isBoolean()) {
                return flag.getAsBoolean();
            }
        }
        return null;
    }

    static void set(JiraTransport transport, String key, boolean watching) throws IOException, InterruptedException {
        var path = JiraPaths.issueResource(key) + "/watchers";
        var account = transport.readObject("/myself").get(JiraResponse.ACCOUNT_ID_FIELD).getAsString();
        if (watching) transport.request("POST", path, JiraResponse.GSON.toJson(account));
        else transport.request("DELETE", path + "?accountId=" + JiraPaths.encode(account), null);
    }
}
