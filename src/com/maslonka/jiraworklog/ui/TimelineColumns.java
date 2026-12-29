package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;

final class TimelineColumns extends JPanel {
    private final int dayWidth;

    private final JPanel grid;

    TimelineColumns(int dayWidth) { this(dayWidth, null); }

    TimelineColumns(int dayWidth, JPanel grid) {
        super(null);
        this.grid = grid;
        this.dayWidth = dayWidth;
    }

    @Override public void doLayout() {
        // The scroll pane can size its header and body viewports independently.
        int count = getComponentCount();
        int width = Math.max(count * dayWidth, grid == null ? getWidth() : grid.getWidth());
        for (int i = 0; i < count; i++) {
            int left = (i * width + count - 1) / count;
            int right = ((i + 1) * width + count - 1) / count;
            getComponent(i).setBounds(left, 0, right - left, getHeight());
        }
    }
}
