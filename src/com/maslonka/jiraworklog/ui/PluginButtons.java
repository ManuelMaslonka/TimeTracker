package com.maslonka.jiraworklog.ui;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToggleButton;

final class PluginButtons {
    private PluginButtons() {}

    static JButton button(String label) { return button(label, null); }
    static JButton button(Icon icon) { return button(null, icon); }

    static JButton button(String label, Icon icon) {
        var button = new JButton(label, icon);
        button.setOpaque(false);
        return button;
    }

    static JToggleButton toggle(String label, Icon icon) {
        var button = new JToggleButton(label, icon);
        button.setOpaque(false);
        return button;
    }

    static JToggleButton toggle(String label, boolean selected) {
        var button = new JToggleButton(label, selected);
        button.setOpaque(false);
        return button;
    }
}
