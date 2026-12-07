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
        var insets = parent.getInsets();
        int available = width - insets.left - insets.right - 2 * getHgap();
        int height = insets.top + insets.bottom + 2 * getVgap();
        int rowWidth = 0;
        int rowHeight = 0;
        for (var child : parent.getComponents()) {
            if (!child.isVisible()) continue;
            var size = child.getPreferredSize();
            if (rowWidth > 0 && rowWidth + getHgap() + size.width > available) {
                height += rowHeight + getVgap();
                rowWidth = 0;
                rowHeight = 0;
            }
            rowWidth += (rowWidth == 0 ? 0 : getHgap()) + size.width;
            rowHeight = Math.max(rowHeight, size.height);
        }
        return new Dimension(preferred.width, height + rowHeight);
    }
}
