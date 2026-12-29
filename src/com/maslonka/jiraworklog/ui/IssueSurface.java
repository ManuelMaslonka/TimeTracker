package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;

class IssueSurface extends JPanel implements Scrollable {
    IssueSurface(LayoutManager layout) {
        super(layout);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return getParent() != null && getParent().getHeight() > getPreferredSize().height; }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return JBUI.scale(24);
    }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(JBUI.scale(24), visible.height - JBUI.scale(24));
    }
}
