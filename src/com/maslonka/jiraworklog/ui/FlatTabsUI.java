package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.GraphicsUtil;
import com.intellij.util.ui.JBUI;

import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

/** Tab names on a line, the selected one is blue and underlined. */
final class FlatTabsUI extends BasicTabbedPaneUI {
    @Override protected void installDefaults() {
        super.installDefaults();
        tabInsets = JBUI.insets(7, 9);
        tabAreaInsets = JBUI.emptyInsets();
        selectedTabPadInsets = JBUI.emptyInsets();
        contentBorderInsets = new Insets(JBUI.scale(1), 0, 0, 0);
    }

    @Override protected boolean shouldRotateTabRuns(int placement) { return false; }

    @Override protected void paintTab(Graphics graphics, int placement, Rectangle[] tabs, int index, Rectangle icon, Rectangle text) {
        var g = (Graphics2D) graphics.create();
        try {
            GraphicsUtil.setupAntialiasing(g);
            var tab = tabs[index];
            boolean selected = tabPane.getSelectedIndex() == index;
            if (getRolloverTab() == index) Look.round(g, tab.x, tab.y, tab.width, tab.height, Look.HOVER, null);
            if (selected && tabPane.isFocusOwner()) Look.round(g, tab.x, tab.y, tab.width, tab.height, null, Look.KEY);
            String title = tabPane.getTitleAt(index);
            g.setFont(tabPane.getFont());
            var metrics = g.getFontMetrics();
            g.setColor(selected ? Look.KEY : Look.TEXT);
            g.drawString(title, tab.x + (tab.width - metrics.stringWidth(title)) / 2,
                    tab.y + (tab.height - metrics.getHeight()) / 2 + metrics.getAscent());
            if (selected) {
                g.setColor(Look.ACCENT);
                g.fillRect(tab.x, tab.y + tab.height - JBUI.scale(2), tab.width, JBUI.scale(2));
            }
        } finally {
            g.dispose();
        }
    }

    @Override protected void paintContentBorder(Graphics g, int placement, int selected) {
        var insets = tabPane.getInsets();
        g.setColor(TimelineColors.GRID);
        g.fillRect(insets.left, insets.top + calculateTabAreaHeight(placement, runCount, maxTabHeight),
                tabPane.getWidth() - insets.left - insets.right, JBUI.scale(1));
    }
}
