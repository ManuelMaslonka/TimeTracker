package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JPanel;
import java.awt.Graphics;

final class TimelineHourLabels extends JPanel {
    private final int hourHeight;
    TimelineHourLabels(int hourHeight) { this.hourHeight = hourHeight; }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.setColor(getForeground());
        for (int hour = 0; hour < 24; hour++) {
            graphics.drawString(hour + ":00", JBUI.scale(5), hour * hourHeight + JBUI.scale(13));
        }
    }
}
