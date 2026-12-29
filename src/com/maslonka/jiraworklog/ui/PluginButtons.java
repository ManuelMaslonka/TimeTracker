package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToggleButton;

final class PluginButtons {
    private PluginButtons() {}

    static JButton button(String label) { return button(label, null); }
    static JButton button(Icon icon) { return button(null, icon); }

    static JButton button(String label, Icon icon) {
        if (label != null) return new FlatButton(label, icon);
        var button = new FlatButton(null, icon, FlatButtonUI.Kind.PLAIN);
        button.setPreferredSize(JBUI.size(28, 28));
        return button;
    }

    static JButton compact(Icon icon, String label) {
        var button = new FlatButton(null, icon);
        styleCompact(button, label);
        return button;
    }

    static void styleCompact(FlatButton button, String label) {
        button.kind(FlatButtonUI.Kind.PLAIN);
        button.setPreferredSize(JBUI.size(28, 28));
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
    }

    static JButton primary(String label) {
        return new FlatButton(label, WHITE_PLUS, FlatButtonUI.Kind.PRIMARY);
    }

    static JButton danger(String label, Icon icon) {
        return new FlatButton(label, icon, FlatButtonUI.Kind.PLAIN).tone(Look.RED);
    }

    static JToggleButton toggle(String label, Icon icon) { return new FlatToggle(label, icon, FlatButtonUI.Kind.CHOICE); }

    static JToggleButton toggle(String label, boolean selected) {
        var button = toggle(label, null);
        button.setSelected(selected);
        return button;
    }

    private static final Icon WHITE_PLUS = new Icon() {
        @Override public void paintIcon(java.awt.Component component, java.awt.Graphics g, int x, int y) {
            g.setColor(java.awt.Color.WHITE);
            int size = getIconWidth();
            int line = Math.max(1, JBUI.scale(3) / 2);
            g.fillRect(x, y + (size - line) / 2, size, line);
            g.fillRect(x + (size - line) / 2, y, line, size);
        }
        @Override public int getIconWidth() { return JBUI.scale(11); }
        @Override public int getIconHeight() { return JBUI.scale(11); }
    };
}
