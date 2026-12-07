package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

final class TimelineTileDrag extends MouseAdapter {
    private final JButton button;
    private final boolean canResize;
    private final TimelineTileGesture gesture;

    TimelineTileDrag(JButton button, TimelineLayout.Slot slot, boolean canResize, TimelineCanvas canvas) {
        this.button = button;
        this.canResize = canResize;
        gesture = new TimelineTileGesture(button, slot, canvas);
    }

    boolean moved() { return gesture.moved(); }
    private boolean onBottomEdge(MouseEvent event) {
        return canResize && event.getY() >= button.getHeight() - JBUI.scale(6);
    }

    @Override public void mouseMoved(MouseEvent event) {
        button.setCursor(Cursor.getPredefinedCursor(onBottomEdge(event) ? Cursor.S_RESIZE_CURSOR : Cursor.MOVE_CURSOR));
    }
    @Override public void mousePressed(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) gesture.start(event, onBottomEdge(event));
    }
    @Override public void mouseDragged(MouseEvent event) { gesture.move(event); }
    @Override public void mouseReleased(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) gesture.finish();
    }
}
