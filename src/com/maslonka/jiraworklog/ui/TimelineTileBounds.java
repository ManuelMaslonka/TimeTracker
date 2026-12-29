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
            int gap = JBUI.scale(3);
            button.setBounds(left + gap, y, Math.max(1, right - left - 2 * gap), Math.max(1, bottom - y));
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
        int width = font.stringWidth(label) + JBUI.scale(2);
        int height = font.getHeight();
        boolean fits = available >= width && button.getHeight() >= height;
        int top = Math.min(inset.top, (button.getHeight() - height) / 2);
        link.setText(label);
        link.setVisible(fits);
        link.setBounds(inset.left, top, width, height);
        int gap = JBUI.scale(4);
        int durationWidth = duration.getPreferredSize().width;
        boolean inline = fits && available >= width + gap + durationWidth;
        int next = inset.top + height;
        if (inline) {
            duration.setVisible(true);
            duration.setBounds(button.getWidth() - inset.right - durationWidth, top, durationWidth, height);
        } else if (fits) {
            next = line(button, duration, next, available);
        } else {
            duration.setVisible(available > 0);
            duration.setBounds(inset.left, (button.getHeight() - height) / 2, Math.max(0, available), height);
        }
        next = line(button, (JLabel) button.getComponent(2), next, available);
        var interval = (JLabel) button.getComponent(3);
        line(button, interval, next, available);
        if (interval.getPreferredSize().width > available) interval.setVisible(false);
    }

    private static int line(JButton button, JLabel label, int top, int width) {
        int height = label.getPreferredSize().height;
        if (label instanceof WrappedLabel wrapped && width > 0) {
            int room = (button.getHeight() - button.getInsets().bottom - top) / Math.max(1, height);
            height *= Math.clamp(room, 1, wrapped.lines(width).size());
        }
        label.setVisible(width > 0 && top + height <= button.getHeight() - button.getInsets().bottom);
        label.setBounds(button.getInsets().left, top, Math.max(0, width), height);
        return top + height;
    }
}
