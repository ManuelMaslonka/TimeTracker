package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailPlacementControl {
    private IssueDetailPlacementControl() {}

    static void addTo(JPanel toolbar, IssueSplitPane split) {
        var placement = new javax.swing.JComboBox<>(IssueDetailPlacement.values());
        var placementLabel = new javax.swing.JLabel(text("issue.layout.label"));
        placementLabel.setLabelFor(placement);
        var preferences = com.intellij.ide.util.PropertiesComponent.getInstance();
        String placementKey = "jira.worklog.tracker.issue.layout";
        for (var option : IssueDetailPlacement.values()) {
            if (option.name().equals(preferences.getValue(placementKey))) placement.setSelectedItem(option);
        }
        var initialPlacement = (IssueDetailPlacement) placement.getSelectedItem();
        split.setPlacement(initialPlacement);
        placement.addActionListener(_ -> {
            var selected = (IssueDetailPlacement) placement.getSelectedItem();
            if (selected == null) return;
            split.setPlacement(selected);
            preferences.setValue(placementKey, selected.name());
        });
        toolbar.add(placementLabel);
        toolbar.add(placement);
    }

}
