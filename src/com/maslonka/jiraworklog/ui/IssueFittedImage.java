package com.maslonka.jiraworklog.ui;

import javax.swing.Icon;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

final class IssueFittedImage extends JPanel {
    private final Icon image;

    IssueFittedImage(Icon image, String filename) {
        this.image = image;
        getAccessibleContext().setAccessibleName(filename);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        double scale = Math.min((double) (getWidth() - 24) / image.getIconWidth(),
                (double) (getHeight() - 24) / image.getIconHeight());
        if (scale <= 0) return;
        var paint = (Graphics2D) graphics.create();
        try {
            paint.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            paint.translate((getWidth() - image.getIconWidth() * scale) / 2,
                    (getHeight() - image.getIconHeight() * scale) / 2);
            paint.scale(scale, scale);
            image.paintIcon(this, paint, 0, 0);
        } finally {
            paint.dispose();
        }
    }
}
