package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class EstimateBar extends JPanel {
    private double ratio;

    EstimateBar() {
        setOpaque(false);
        setPreferredSize(JBUI.size(180, 12));
    }

    void showRatio(double ratio, String value) {
        this.ratio = ratio;
        getAccessibleContext().setAccessibleName(text("issue.worklog.progress") + " · " + value);
        setToolTipText(value);
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var paint = (Graphics2D) graphics.create();
        try {
            paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int height = Math.min(getHeight(), JBUI.scale(5));
            int y = (getHeight() - height) / 2;
            paint.setColor(Look.TRACK);
            var track = new java.awt.geom.RoundRectangle2D.Double(0, y, getWidth(), height, height, height);
            paint.fill(track);
            paint.setColor(ratio > 1 ? Look.AMBER : Look.GREEN);
            track.setFrame(0, y, (double) Math.round(getWidth() * Math.min(1, ratio)), height);
            paint.fill(track);
        } finally {
            paint.dispose();
        }
    }
}
