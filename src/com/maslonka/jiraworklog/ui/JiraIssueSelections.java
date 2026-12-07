package com.maslonka.jiraworklog.ui;

import javax.swing.ListSelectionModel;
import java.util.List;

final class JiraIssueSelections {
    private JiraIssueSelections() {}

    static void link(List<ListSelectionModel> models) {
        for (var selected : models) {
            selected.addListSelectionListener(event -> {
                if (event.getValueIsAdjusting() || selected.isSelectionEmpty()) return;
                for (var other : models) {
                    if (other != selected) other.clearSelection();
                }
            });
        }
    }

}
