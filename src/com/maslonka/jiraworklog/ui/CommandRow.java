package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Keeps commands reachable when the tool window is docked in a narrow pane. */
final class CommandRow extends FlowLayout {
    private static final String AT_END = "commandRow.atEnd";
    private int laidOutWidth = -1;
    CommandRow() {
        super(LEADING, JBUI.scale(6), JBUI.scale(4));
    }

    @Override public void layoutContainer(Container parent) {
        super.layoutContainer(parent);
        if (laidOutWidth != parent.getWidth()) {
            laidOutWidth = parent.getWidth();
            // Swing marks the parents as valid after this layout, so a request made now is lost.
            if (parent instanceof javax.swing.JComponent component) javax.swing.SwingUtilities.invokeLater(component::revalidate);
        }
        push(parent);
    }

    /** Moves the component and those after it to the end of the row. */
    static <T extends javax.swing.JComponent> T atEnd(T component) {
        component.putClientProperty(AT_END, true);
        return component;
    }

    private static void push(Container parent) {
        var visible = java.util.Arrays.stream(parent.getComponents()).filter(java.awt.Component::isVisible).toList();
        for (int i = 0; i < visible.size(); i++) {
            if (!(visible.get(i) instanceof javax.swing.JComponent first) || first.getClientProperty(AT_END) == null) continue;
            int end = i;
            while (end + 1 < visible.size() && visible.get(end + 1).getX() > visible.get(end).getX()) end++;
            var last = visible.get(end);
            int space = parent.getWidth() - parent.getInsets().right - JBUI.scale(6) - last.getX() - last.getWidth();
            for (var child : visible.subList(i, end + 1)) child.setLocation(child.getX() + Math.max(0, space), child.getY());
            return;
        }
    }

    @Override public Dimension minimumLayoutSize(Container parent) {
        var minimum = super.minimumLayoutSize(parent);
        var insets = parent.getInsets();
        minimum.width = java.util.Arrays.stream(parent.getComponents()).filter(java.awt.Component::isVisible)
                .mapToInt(child -> child.getMinimumSize().width).max().orElse(0)
                + insets.left + insets.right + 2 * getHgap();
        return minimum;
    }

    @Override public Dimension preferredLayoutSize(Container parent) {
        var preferred = super.preferredLayoutSize(parent);
        int width = parent.getWidth();
        if (width <= 0 || preferred.width <= width) return preferred;
        return WrappedCommandSize.preferred(parent, preferred, width, getHgap(), getVgap());
    }
}
