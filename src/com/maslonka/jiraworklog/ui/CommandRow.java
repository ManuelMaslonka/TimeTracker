package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Keeps commands reachable when the tool window is docked in a narrow pane. */
final class CommandRow extends FlowLayout {
    private int laidOutWidth = -1;
    CommandRow() {
        super(LEADING, JBUI.scale(6), JBUI.scale(4));
    }

    @Override public void layoutContainer(Container parent) {
        super.layoutContainer(parent);
        if (laidOutWidth != parent.getWidth()) {
            laidOutWidth = parent.getWidth();
            if (parent instanceof javax.swing.JComponent component) component.revalidate();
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
