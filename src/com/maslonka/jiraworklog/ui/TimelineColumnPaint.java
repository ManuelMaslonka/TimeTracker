package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.time.format.DateTimeFormatter;
import java.time.ZonedDateTime;
import java.time.LocalDate;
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

    static void now(JPanel column, Graphics graphics, int hourHeight, LocalDate day, ZonedDateTime time) {
        if (day.isAfter(time.toLocalDate())) return;
        int y = (time.getHour() * 60 + time.getMinute()) * hourHeight / 60;
        int thickness = JBUI.scale(2);
        if (day.isBefore(time.toLocalDate())) {
            graphics.setColor(NOW_DASH);
            int dash = JBUI.scale(4);
            for (int x = 0; x < column.getWidth(); x += 2 * dash) {
                graphics.fillRect(x, y, Math.min(dash, column.getWidth() - x), thickness);
            }
            return;
        }
        int dot = JBUI.scale(8);
        var marker = (Graphics2D) graphics.create();
        try {
            marker.setColor(NOW);
            marker.fillRect(dot / 2, y, Math.max(0, column.getWidth() - dot / 2), thickness);
            marker.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            marker.fill(new Ellipse2D.Double(0, y + (thickness - dot) / 2.0, dot, dot));
        } finally {
            marker.dispose();
        }
    }

    private static String timeAt(int minute) {
        return minute == TimelineLayout.MINUTES_PER_DAY ? "24:00"
                : TIME.format(java.time.LocalTime.ofSecondOfDay(minute * 60L));
    }
}
