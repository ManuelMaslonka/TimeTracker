package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

class IssueSurface extends JPanel {
    IssueSurface(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var surface = (Graphics2D) graphics.create();
        try {
            surface.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int radius = JBUI.scale(14);
            surface.setColor(JBColor.namedColor("Table.background", getBackground()));
            surface.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            surface.setColor(JBColor.border());
            surface.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        } finally {
            surface.dispose();
        }
    }
}
