package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;

final class TimelineTileBounds {
    private TimelineTileBounds() {}

    static void layout(JPanel column, java.util.List<TimelineLayout.Block> blocks, int hourHeight) {
        for (int i = 0; i < blocks.size(); i++) {
            var block = blocks.get(i);
            int left = column.getWidth() * block.lane() / block.lanes();
            int right = column.getWidth() * (block.lane() + 1) / block.lanes();
            int y = block.slot().from() * hourHeight / 60;
            int bottom = block.slot().until() * hourHeight / 60;
            column.getComponent(i).setBounds(left + 2, y + 1, Math.max(1, right - left - 4), Math.max(1, bottom - y - 2));
        }
    }
}
