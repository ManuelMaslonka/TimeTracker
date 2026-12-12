package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

final class IssueFilterMenu extends JButton {
    private final String label;
    private final Set<String> selected = new TreeSet<>();
    private List<String> options = List.of();
    private final transient Function<String, Icon> optionIcon;
    private final transient Runnable changed;
    private final transient Runnable refresh;

    IssueFilterMenu(String label, Function<String, Icon> optionIcon, Runnable changed, Runnable refresh) {
        super(label + " ▾");
        PluginButtons.style(this);
        this.label = label;
        this.optionIcon = optionIcon;
        this.changed = changed;
        this.refresh = refresh;
        addActionListener(_ -> openMenu());
    }

    void options(List<String> values) { options = values.stream().distinct().sorted().toList(); }
    boolean matches(String value) { return selected.isEmpty() || selected.contains(value); }
    void clear() { selected.clear(); updateSelection(); }

    private void updateSelection() {
        setText(label + (selected.isEmpty() ? "" : " (" + selected.size() + ")") + " ▾");
        changed.run();
    }

    private void openMenu() {
        var values = new TreeSet<>(options);
        values.addAll(selected);
        IssueFilterPopup.show(this, values, selected, this::updateSelection, refresh, optionIcon);
    }
}
