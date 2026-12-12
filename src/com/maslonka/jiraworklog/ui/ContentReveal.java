package com.maslonka.jiraworklog.ui;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.Consumer;

final class ContentReveal {
    private static final long DURATION_NANOS = 150_000_000L;
    private static final float INITIAL_OPACITY = 0.65f;
    private final Timer timer;
    private long started;

    ContentReveal(JComponent component) {
        timer = new Timer(16, event -> {
            if (!component.isShowing() || elapsed() >= 1.0) stop();
            component.repaint();
        });
        timer.setInitialDelay(0);
    }

    void play(JComponent component) {
        if (!component.isShowing() || Boolean.getBoolean("jiraworklog.reduceMotion")) return;
        started = System.nanoTime();
        timer.restart();
        component.repaint();
    }

    void stop() { timer.stop(); }

    void paint(Graphics graphics, Consumer<Graphics> painter) {
        if (!timer.isRunning() || !(graphics instanceof Graphics2D)) {
            painter.accept(graphics);
            return;
        }
        var copy = (Graphics2D) graphics.create();
        try {
            double remaining = 1.0 - Math.min(1.0, elapsed());
            float opacity = (float) (1.0 - (1.0 - INITIAL_OPACITY) * remaining * remaining * remaining);
            copy.setComposite(AlphaComposite.SrcOver.derive(opacity));
            painter.accept(copy);
        } finally {
            copy.dispose();
        }
    }

    private double elapsed() { return (System.nanoTime() - started) / (double) DURATION_NANOS; }
}
