package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToggleButton;

final class PluginButtons {
    private PluginButtons() {}

    static JButton button(String label) { return button(label, null); }
    static JButton button(Icon icon) { return button(null, icon); }

    static JButton button(String label, Icon icon) {
        var button = new JButton(label, icon);
        style(button);
        if (label == null && icon != null) button.setPreferredSize(JBUI.size(28, 28));
        return button;
    }

    static JButton compact(Icon icon, String label) {
        var button = button(icon);
        styleCompact(button, label);
        return button;
    }

    static void styleCompact(JButton button, String label) {
        style(button);
        button.setPreferredSize(JBUI.size(28, 28));
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
    }

    static JToggleButton toggle(String label, Icon icon) {
        var button = new JToggleButton(label, icon);
        style(button);
        return button;
    }

    static JToggleButton toggle(String label, boolean selected) {
        var button = new JToggleButton(label, selected);
        style(button);
        return button;
    }
    static void style(AbstractButton button) {
        button.setOpaque(false);
        button.setMargin(JBUI.insets(4, 10));
        button.setIconTextGap(JBUI.scale(6));
        button.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
    }
}
