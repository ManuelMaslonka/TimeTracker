package com.maslonka.jiraworklog.ui;

import javax.swing.JPanel;
import java.awt.Cursor;
import java.awt.Graphics;
import java.time.DayOfWeek;
import java.time.LocalDate;
import static com.maslonka.jiraworklog.ui.TimelineColors.*;

final class TimelineDayColumn extends JPanel {
    private final LocalDate day;
    private final transient java.util.List<TimelineLayout.Block> blocks;
    private final transient TimelineCanvas canvas;
    private final transient TimelineRangeDrag drag;

    TimelineDayColumn(LocalDate day, java.util.List<TimelineLayout.Block> blocks, TimelineCanvas canvas) {
        super(null);
        this.day = day;
        this.blocks = blocks;
        this.canvas = canvas;
        shade();
        for (var block : blocks) add(TimelineTile.create(day, block.slot(), canvas));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        drag = new TimelineRangeDrag(this, day, canvas);
        addMouseListener(drag);
        addMouseMotionListener(drag);
    }

    void shade() {
        boolean weekend = day.getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue();
        setBackground(!WorklogDayMarker.at(day).personal().isEmpty() ? DAY_OFF : weekend ? WEEKEND : SURFACE);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        TimelineColumnPaint.grid(this, graphics, canvas.hourHeight);
    }

    @Override protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        var preview = canvas.editPreview;
        var highlight = preview != null && day.equals(preview.range().day()) ? preview.range() : drag.range();
        if (highlight != null) TimelineColumnPaint.range(this, graphics, canvas.hourHeight, highlight);
        canvas.paintNow(this, graphics, day);
    }

    @Override public void doLayout() { TimelineTileBounds.layout(this, blocks, canvas.hourHeight); }
}
