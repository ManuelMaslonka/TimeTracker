package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.util.IconLoader;
import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.Icon;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import java.awt.*;

/** Colors, icons and shapes shared by the three tabs. */
final class Look {
    static final Color TEXT = new JBColor(0x24262B, 0xDFE1E5);
    static final Color MUTED = new JBColor(0x616672, 0xA0A4AD);
    static final Color KEY = new JBColor(0x285EC5, 0x8BAAFF);
    static final Color ACCENT = new JBColor(0x3574E8, 0x3574E8);
    static final Color SELECTED = new JBColor(0xE1EBFF, 0x263B60);
    static final Color HOVER = new JBColor(0xEDF0F5, 0x303238);
    static final Color TRACK = new JBColor(0xE2E5EB, 0x3A3D45);
    static final Color GREEN = new JBColor(0x28794B, 0x73B88A);
    static final Color AMBER = new JBColor(0x99630E, 0xE4B46C);
    static final Color RED = new JBColor(0xC2383E, 0xE2777B);
    /** Behind blue text such as a status. */
    static final Color TINT = new JBColor(0xE5ECF8, 0x2B303D);
    static final Color GREEN_TINT = new JBColor(0xE5EFE9, 0x28312E);

    private Look() {}

    static Icon icon(String name) { return IconLoader.getIcon("/icons/look/" + name + ".svg", Look.class); }

    static Font small(Font font) { return font.deriveFont(font.getSize2D() * .85f); }

    static void round(Graphics graphics, int x, int y, int width, int height, Color fill, Color line) {
        var g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = JBUI.scale(8);
            if (fill != null) {
                g.setColor(fill);
                g.fillRoundRect(x, y, width, height, arc, arc);
            }
            if (line != null) {
                g.setColor(line);
                g.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
            }
        } finally {
            g.dispose();
        }
    }

    static void bar(Graphics graphics, int x, int y, int width, int height, double ratio, Color color) {
        var g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(TRACK);
            g.fillRoundRect(x, y, width, height, height, height);
            g.setColor(color);
            g.fillRoundRect(x, y, (int) Math.round(width * Math.clamp(ratio, 0, 1)), height, height, height);
        } finally {
            g.dispose();
        }
    }

    static Border roundLine() {
        return new AbstractBorder() {
            @Override public Insets getBorderInsets(Component component, Insets insets) {
                insets.set(1, 1, 1, 1);
                return insets;
            }
            @Override public void paintBorder(Component component, Graphics g, int x, int y, int width, int height) {
                round(g, x, y, width, height, null, TimelineColors.GRID);
            }
        };
    }

    static Icon dot(java.util.function.Supplier<Color> color) {
        return new Icon() {
            @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
                var g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(color.get());
                g.fillOval(x, y, getIconWidth(), getIconHeight());
                g.dispose();
            }
            @Override public int getIconWidth() { return JBUI.scale(7); }
            @Override public int getIconHeight() { return JBUI.scale(7); }
        };
    }

    /** A box with a thin border and round corners. */
    static class Box extends JPanel {
        private final Color fill;
        private final Color line;

        Box(LayoutManager layout, Color fill) { this(layout, fill, TimelineColors.GRID); }

        Box(LayoutManager layout, Color fill, Color line) {
            super(layout);
            this.fill = fill;
            this.line = line;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) { round(g, 0, 0, getWidth(), getHeight(), fill, null); }

        /** The line is above the content, which has square corners. */
        @Override protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            round(g, 0, 0, getWidth(), getHeight(), null, line);
        }
    }

    /** Gives the background of the plugin to all panels that still have the one of the IDE. */
    static <T extends Component> T surface(T component) {
        boolean panel = component instanceof JPanel || component instanceof javax.swing.JViewport
                || component instanceof javax.swing.JScrollPane || component instanceof javax.swing.JSplitPane
                || component instanceof javax.swing.JTabbedPane
                || component instanceof javax.swing.JTable || component instanceof javax.swing.JTree;
        if (panel && (!component.isBackgroundSet() || component.getBackground() instanceof javax.swing.plaf.UIResource)) {
            component.setBackground(TimelineColors.SURFACE);
        }
        if (component instanceof javax.swing.JScrollBar bar) bar.setBackground(TimelineColors.SURFACE);
        if (component instanceof Container container) {
            for (var child : container.getComponents()) surface(child);
        }
        return component;
    }

    /** A short text on a tinted background, for example a status. */
    static final class Pill extends javax.swing.JLabel {
        private Color tint = TINT;

        Pill() {
            putClientProperty("html.disable", true);
            setFont(small(getFont()));
            setBorder(JBUI.Borders.empty(3, 6));
            setForeground(KEY);
        }

        void category(String category) {
            boolean done = "done".equals(category);
            tint = done ? GREEN_TINT : TINT;
            setForeground(done ? GREEN : KEY);
        }

        @Override protected void paintComponent(Graphics g) {
            if (!getText().isEmpty()) round(g, 0, 0, getWidth(), getHeight(), tint, null);
            super.paintComponent(g);
        }
    }
}
