package com.maslonka.jiraworklog.ui;

import java.awt.Container;
import java.awt.Dimension;

final class WrappedCommandSize {
    private WrappedCommandSize() {}

    static Dimension preferred(Container parent, Dimension preferred, int width, int horizontalGap, int verticalGap) {
        var insets = parent.getInsets();
        int available = width - insets.left - insets.right - 2 * horizontalGap;
        int height = insets.top + insets.bottom + 2 * verticalGap;
        int rowWidth = 0;
        int rowHeight = 0;
        for (var child : parent.getComponents()) {
            if (!child.isVisible()) continue;
            var size = child.getPreferredSize();
            if (rowWidth > 0 && rowWidth + horizontalGap + size.width > available) {
                height += rowHeight + verticalGap;
                rowWidth = 0;
                rowHeight = 0;
            }
            rowWidth += (rowWidth == 0 ? 0 : horizontalGap) + size.width;
            rowHeight = Math.max(rowHeight, size.height);
        }
        return new Dimension(preferred.width, height + rowHeight);
    }
}
