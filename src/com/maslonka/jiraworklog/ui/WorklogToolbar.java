package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.util.List;

final class WorklogToolbar {
    private WorklogToolbar() {}

    static JPanel create(List<JComponent> ranges, List<JComponent> actions) {
        var toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.add(row(ranges));
        toolbar.add(row(actions));
        return toolbar;
    }

    private static JPanel row(List<JComponent> components) {
        var row = new JPanel(new CommandRow());
        components.forEach(row::add);
        return row;
    }
}
