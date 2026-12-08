package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;
import javax.swing.JButton;
import com.intellij.util.ui.JBUI;

final class TimelineTileBounds {
    private TimelineTileBounds() {}

    static void layout(JPanel column, java.util.List<TimelineLayout.Block> blocks, int hourHeight) {
        for (int i = 0; i < blocks.size(); i++) {
            var block = blocks.get(i);
            int left = column.getWidth() * block.lane() / block.lanes();
            int right = column.getWidth() * (block.lane() + 1) / block.lanes();
            int y = block.slot().from() * hourHeight / 60;
            int bottom = block.slot().until() * hourHeight / 60;
            var button = (JButton) column.getComponent(i);
            button.setBounds(left + 2, y + 1, Math.max(1, right - left - 4), Math.max(1, bottom - y - 2));
            button.setText(label(button, block.slot()));
        }
    }

    private static String label(JButton button, TimelineLayout.Slot slot) {
        var insets = button.getInsets();
        var font = button.getFontMetrics(button.getFont());
        int width = button.getWidth() - insets.left - insets.right;
        String key = slot.issue().key();
        if (button.getHeight() < font.getHeight() + insets.top + JBUI.scale(2)
                || width < font.stringWidth(key)) return "";
        String full = key + " · " + slot.entry().duration().exact();
        return width >= font.stringWidth(full) ? full : key;
    }
}
