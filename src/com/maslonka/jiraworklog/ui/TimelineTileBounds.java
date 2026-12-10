package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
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
            layoutLabel(button, block.slot().issue().key());
        }
    }

    private static void layoutLabel(JButton button, String key) {
        var link = (JButton) button.getComponent(0);
        var duration = (JLabel) button.getComponent(1);
        var inset = button.getInsets();
        var font = link.getFontMetrics(link.getFont());
        int available = button.getWidth() - inset.left - inset.right;
        String label = available >= font.stringWidth(key) ? key : "↗";
        int width = font.stringWidth(label);
        int height = font.getHeight();
        boolean fits = available >= width && button.getHeight() >= inset.top + height + JBUI.scale(2);
        link.setText(label);
        link.setVisible(fits);
        link.setBounds(inset.left, inset.top, width, height);
        int gap = JBUI.scale(6);
        duration.setVisible(fits && available >= width + gap + duration.getPreferredSize().width);
        duration.setBounds(inset.left + width + gap, inset.top, duration.getPreferredSize().width, height);
    }
}
