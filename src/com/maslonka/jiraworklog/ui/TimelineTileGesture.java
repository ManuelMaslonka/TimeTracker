package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Point;
import java.awt.event.MouseEvent;

final class TimelineTileGesture {
    private final JButton button;
    private final TimelineLayout.Slot slot;
    private final TimelineCanvas canvas;
    private Point anchor;
    private boolean resize;
    private boolean moved;

    TimelineTileGesture(JButton button, TimelineLayout.Slot slot, TimelineCanvas canvas) {
        this.button = button;
        this.slot = slot;
        this.canvas = canvas;
    }

    boolean moved() { return moved; }
    void start(MouseEvent event, boolean resize) {
        anchor = SwingUtilities.convertPoint(button, event.getPoint(), canvas.days);
        this.resize = resize;
        moved = false;
    }

    void move(MouseEvent event) {
        if (anchor == null) return;
        Point point = SwingUtilities.convertPoint(button, event.getPoint(), canvas.days);
        if (!moved && anchor.distance(point) < JBUI.scale(4)) return;
        moved = true;
        button.getModel().setArmed(false);
        canvas.editPreview = TimelineTileDestination.edit(canvas, slot, point, anchor, resize);
        canvas.days.repaint();
    }

    void finish() {
        if (anchor == null) return;
        anchor = null;
        var selected = canvas.editPreview;
        canvas.editPreview = null;
        canvas.days.repaint();
        if (moved) SwingUtilities.invokeLater(() -> {
            moved = false;
            if (selected != null) canvas.editRange.accept(selected);
        });
    }
}
