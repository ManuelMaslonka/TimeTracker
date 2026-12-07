package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssuePickerPin {
    private IssuePickerPin() {}

    static void bind(IssuePickerForm form, String site) {
        var results = form.results;
        var pin = form.pin;
        Runnable updatePin = () -> {
            var issue = results.selected();
            pin.setEnabled(issue != null && site != null);
            boolean pinned = issue != null && IssueShortcuts.load(site).isPinned(issue.key());
            pin.setText((pinned ? "★ " : "☆ ") + text(pinned ? "issue.shortcuts.unpin" : "issue.shortcuts.pin"));
        };
        results.addListSelectionListener(_ -> updatePin.run());
        pin.addActionListener(_ -> {
            var issue = results.selected();
            if (issue == null || !java.util.Objects.equals(site, JiraConnection.configuredSite())) return;
            IssueShortcuts.toggle(site, issue);
            results.groups.populate(site, issue.key());
            updatePin.run();
        });
        results.groups.populate(site, null);
        updatePin.run();
    }

}
