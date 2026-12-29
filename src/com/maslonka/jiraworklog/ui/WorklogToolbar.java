package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.util.List;

final class WorklogToolbar {
    private WorklogToolbar() {}

    static JPanel create(List<JComponent> ranges, List<JComponent> actions) {
        var toolbar = new JPanel(new CommandRow());
        ranges.forEach(toolbar::add);
        actions.forEach(toolbar::add);
        return toolbar;
    }
}
