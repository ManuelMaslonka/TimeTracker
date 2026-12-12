package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;

final class TimelineColumns extends JPanel {
    private final int dayWidth;

    TimelineColumns(int dayWidth) {
        super(null);
        this.dayWidth = dayWidth;
    }

    @Override public void doLayout() {
        // The scroll pane can size its header and body viewports independently.
        for (int i = 0; i < getComponentCount(); i++) {
            getComponent(i).setBounds(i * dayWidth, 0, dayWidth, getHeight());
        }
    }
}
