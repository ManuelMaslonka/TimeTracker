package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.application.WorklogGateway.IssueMatch;

import javax.swing.DefaultListModel;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerGroups {
    private final IssuePickerResults results;
    private List<IssueMatch> found = List.of();
    private boolean assigned = true;

    IssuePickerGroups(IssuePickerResults results) { this.results = results; }

    void replace(List<IssueMatch> issues, boolean assigned, String site) {
        var selected = results.selected();
        found = issues;
        this.assigned = assigned;
        populate(site, selected == null ? null : selected.key());
    }

    void populate(String site, String preferredKey) {
        var matches = (DefaultListModel<IssuePickerRow>) results.getModel();
        matches.clear();
        var seen = new HashSet<String>();
        if (assigned) {
            var shortcuts = IssueShortcuts.load(site);
            addGroup(matches, "issue.shortcuts.pinned", shortcuts.pinned(), seen);
            addGroup(matches, "issue.shortcuts.recent", shortcuts.recent(), seen);
            addGroup(matches, "issue.shortcuts.assigned", found, seen);
        } else {
            addGroup(matches, null, found, seen);
        }
        IssuePickerSelection.restore(results, matches, preferredKey);
    }

    private static void addGroup(DefaultListModel<IssuePickerRow> matches, String label, List<IssueMatch> issues, Set<String> seen) {
        var unique = issues.stream().filter(issue -> seen.add(issue.key())).toList();
        if (unique.isEmpty()) return;
        if (label != null) matches.addElement(new IssuePickerRow(text(label), null));
        for (var issue : unique) matches.addElement(new IssuePickerRow(null, issue));
    }
}
