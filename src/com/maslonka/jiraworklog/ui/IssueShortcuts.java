package com.maslonka.jiraworklog.ui;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.intellij.ide.util.PropertiesComponent;
import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import java.util.List;

final class IssueShortcuts {
    private static final Gson JSON = new Gson();

    private IssueShortcuts() {}

    static IssueShortcutEntries load(String site) {
        if (site != null) {
            String stored = PropertiesComponent.getInstance().getValue(key(site));
            if (stored != null) {
                try {
                    var entries = JSON.fromJson(stored, IssueShortcutEntries.class);
                    if (entries != null) return entries;
                } catch (JsonParseException _) {
                    // Ignore corrupted local preferences.
                }
            }
        }
        return new IssueShortcutEntries(List.of(), List.of());
    }

    static void toggle(String site, IssueMatch issue) {
        if (site != null) save(site, load(site).toggle(issue));
    }

    static void remember(String site, IssueMatch issue) {
        if (site != null) save(site, load(site).remember(issue));
    }

    private static void save(String site, IssueShortcutEntries entries) {
        PropertiesComponent.getInstance().setValue(key(site), JSON.toJson(entries));
    }

    private static String key(String site) {
        return "jira.worklog.tracker.issue.shortcuts." + site;
    }
}
