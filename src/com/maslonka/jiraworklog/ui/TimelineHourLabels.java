package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JPanel;
import java.awt.Graphics;

final class TimelineHourLabels extends JPanel {
    private final int hourHeight;
    TimelineHourLabels(int hourHeight) {
        this.hourHeight = hourHeight;
        setBackground(TimelineColors.SURFACE);
        setFont(getFont().deriveFont(getFont().getSize2D() * .85f));
        setForeground(Look.MUTED);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        com.intellij.util.ui.GraphicsUtil.setupAntialiasing(graphics);
        graphics.setColor(getForeground());
        for (int hour = 0; hour < 24; hour++) {
            String time = hour + ":00";
            int x = getWidth() - graphics.getFontMetrics().stringWidth(time) - JBUI.scale(8);
            graphics.drawString(time, x, hour * hourHeight + JBUI.scale(12));
        }
    }
}
