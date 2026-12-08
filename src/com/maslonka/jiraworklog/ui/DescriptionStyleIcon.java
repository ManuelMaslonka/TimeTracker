package com.maslonka.jiraworklog.ui;

import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Graphics;

record DescriptionStyleIcon(String glyph, int style) implements Icon {
    @Override public int getIconWidth() { return 16; }
    @Override public int getIconHeight() { return 16; }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        var copy = graphics.create();
        try {
            var disabled = UIManager.getColor("Button.disabledText");
            copy.setColor(component.isEnabled() || disabled == null ? component.getForeground() : disabled);
            copy.setFont(component.getFont().deriveFont(style));
            var metrics = copy.getFontMetrics();
            int left = x + (getIconWidth() - metrics.stringWidth(glyph)) / 2;
            int baseline = y + (getIconHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            copy.drawString(glyph, left, baseline);
        } finally {
            copy.dispose();
        }
    }
}
