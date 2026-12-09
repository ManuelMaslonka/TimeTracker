package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class JiraSprintPages {
    private JiraSprintPages() {}

    static List<JsonObject> read(JiraTransport transport, String path) throws IOException, InterruptedException {
        var values = new ArrayList<JsonObject>();
        int start = 0;
        while (true) {
            var page = transport.readObject(JiraSprintRequests.AGILE + path + "&startAt=" + start + "&maxResults=50");
            var batch = page.getAsJsonArray("values");
            for (var value : batch) values.add(value.getAsJsonObject());
            start += batch.size();
            if (batch.isEmpty() || JiraResponse.flag(page, "isLast")
                    || (page.has("total") && start >= page.get("total").getAsInt())) return values;
        }
    }
}
