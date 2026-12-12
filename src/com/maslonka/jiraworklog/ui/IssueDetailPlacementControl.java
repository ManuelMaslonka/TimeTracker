package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class IssueDetailPlacementControl {
    private IssueDetailPlacementControl() {}

    static void addTo(JPanel toolbar, IssueSplitPane split) {
        var placement = new JComboBox<>(IssueDetailPlacement.values());
        ToolbarComboSizing.fit(placement);
        var placementLabel = new JLabel(text("issue.layout.label"));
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
        var group = new JPanel(new FlowLayout(FlowLayout.LEADING, JBUI.scale(6), 0));
        group.setOpaque(false);
        group.add(placementLabel);
        group.add(placement);
        toolbar.add(group);
    }

}
