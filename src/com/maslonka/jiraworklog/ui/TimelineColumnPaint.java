package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.time.format.DateTimeFormatter;
import static com.maslonka.jiraworklog.ui.TimelineColors.*;

final class TimelineColumnPaint {
    private TimelineColumnPaint() {}

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    static void grid(JPanel column, Graphics graphics, int hourHeight) {
        graphics.setColor(GRID);
        graphics.drawLine(column.getWidth() - 1, 0, column.getWidth() - 1, column.getHeight());
        for (int y = 0; y < column.getHeight(); y += hourHeight) graphics.drawLine(0, y, column.getWidth(), y);
    }

    static void range(JPanel column, Graphics graphics, int hourHeight, TimelineLayout.Range range) {
        int y = range.from() * hourHeight / 60;
        int height = (range.until() - range.from()) * hourHeight / 60;
        graphics.setColor(RANGE_FILL);
        graphics.fillRect(1, y, column.getWidth() - 3, height);
        graphics.setColor(RANGE_BORDER);
        graphics.drawRect(1, y, column.getWidth() - 3, height);
        graphics.drawString(timeAt(range.from()) + " – " + timeAt(range.until()), JBUI.scale(5), y + JBUI.scale(13));
    }

    private static String timeAt(int minute) {
        return minute == TimelineLayout.MINUTES_PER_DAY ? "24:00"
                : TIME.format(java.time.LocalTime.ofSecondOfDay(minute * 60L));
    }
}
