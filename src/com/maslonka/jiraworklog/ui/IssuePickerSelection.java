package com.maslonka.jiraworklog.ui;

import javax.swing.DefaultListModel;

final class IssuePickerSelection {
    private IssuePickerSelection() {}

    static void restore(IssuePickerResults results, DefaultListModel<IssuePickerRow> matches, String preferredKey) {
        int first = -1;
        for (int i = 0; i < matches.size(); i++) {
            var issue = matches.get(i).issue();
            if (issue == null) continue;
            if (first < 0) first = i;
            if (issue.key().equals(preferredKey)) {
                results.setSelectedIndex(i);
                return;
            }
        }
        if (first >= 0) results.setSelectedIndex(first);
    }

}
