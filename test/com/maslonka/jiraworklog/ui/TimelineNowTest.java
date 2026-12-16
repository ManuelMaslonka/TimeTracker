package com.maslonka.jiraworklog.ui;

import org.junit.Test;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;
import java.time.ZonedDateTime;
import static org.junit.Assert.assertEquals;

public class TimelineNowTest {
    @Test
    public void paintsDashedBeforeTodaySolidTodayAndNothingAfterToday() {
        var time = ZonedDateTime.parse("2026-12-16T12:15:00+01:00[Europe/Bratislava]");
        var image = new BufferedImage(155, 1584, BufferedImage.TYPE_INT_ARGB);
        var column = new JPanel();
        column.setSize(155, 1584);
        var graphics = image.createGraphics();
        try {
            TimelineColumnPaint.now(column, graphics, 66, time.toLocalDate().plusDays(1), time);
            assertEquals(0, image.getRGB(0, 808));
            TimelineColumnPaint.now(column, graphics, 66, time.toLocalDate().minusDays(1), time);
            assertEquals(TimelineColors.NOW_DASH.getRGB(), image.getRGB(0, 808));
            assertEquals(0, image.getRGB(com.intellij.util.ui.JBUI.scale(4), 808));
            TimelineColumnPaint.now(column, graphics, 66, time.toLocalDate(), time);
            assertEquals(TimelineColors.NOW.getRGB(), image.getRGB(100, 808));
        } finally {
            graphics.dispose();
        }
    }
}
