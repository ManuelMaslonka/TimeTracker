package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;

final class TimelineRangeDrag extends MouseAdapter {
    private final JPanel column;
    private final LocalDate day;
    private final TimelineCanvas canvas;
    private int anchorY = -1;
    private TimelineLayout.Range range;

    TimelineRangeDrag(JPanel column, LocalDate day, TimelineCanvas canvas) {
        this.column = column;
        this.day = day;
        this.canvas = canvas;
    }

    TimelineLayout.Range range() { return range; }

    @Override public void mousePressed(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) anchorY = event.getY();
    }

    @Override public void mouseDragged(MouseEvent event) {
        if (anchorY < 0) return;
        range = Math.abs(event.getY() - anchorY) < JBUI.scale(4) ? null : selection(event);
        column.repaint();
    }

    @Override public void mouseReleased(MouseEvent event) {
        if (anchorY < 0 || !SwingUtilities.isLeftMouseButton(event)) return;
        var selected = range == null ? null : selection(event);
        range = null;
        anchorY = -1;
        column.repaint();
        if (selected != null) canvas.logRange.accept(selected);
    }

    private TimelineLayout.Range selection(MouseEvent event) {
        return TimelineLayout.snapRange(day, minuteAt(anchorY), minuteAt(event.getY()));
    }
    private int minuteAt(int y) { return Math.round((float) y * 60 / canvas.hourHeight); }
}
