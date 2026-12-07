package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import java.util.ArrayList;
import java.util.List;

record IssueShortcutEntries(List<IssueMatch> pinned, List<IssueMatch> recent) {
    IssueShortcutEntries {
        pinned = pinned == null ? List.of() : List.copyOf(pinned);
        recent = recent == null ? List.of() : List.copyOf(recent);
    }

    boolean isPinned(String key) {
        return pinned.stream().anyMatch(issue -> issue.key().equals(key));
    }

    IssueShortcutEntries toggle(IssueMatch issue) {
        var next = new ArrayList<>(pinned);
        if (!next.removeIf(item -> item.key().equals(issue.key()))) next.addFirst(issue);
        return new IssueShortcutEntries(next, recent);
    }

    IssueShortcutEntries remember(IssueMatch issue) {
        IssueMatch saved = issue;
        if (issue.summary().isBlank()) {
            saved = java.util.stream.Stream.concat(pinned.stream(), recent.stream())
                    .filter(item -> item.key().equals(issue.key()) && !item.summary().isBlank())
                    .findFirst().orElse(issue);
        }
        var newest = new ArrayList<>(recent);
        newest.removeIf(item -> item.key().equals(issue.key()));
        newest.addFirst(saved);
        if (newest.size() > 10) newest.subList(10, newest.size()).clear();
        var pins = new ArrayList<>(pinned);
        for (int i = 0; i < pins.size(); i++) {
            if (pins.get(i).key().equals(saved.key())) pins.set(i, saved);
        }
        return new IssueShortcutEntries(pins, newest);
    }
}
