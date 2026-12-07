package com.maslonka.jiraworklog.infrastructure;


import com.google.gson.JsonObject;
import com.google.gson.JsonParser;



import static com.maslonka.jiraworklog.infrastructure.JiraTestJson.json;

final class JiraTestJson {
    private JiraTestJson() {}

    static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }
}
