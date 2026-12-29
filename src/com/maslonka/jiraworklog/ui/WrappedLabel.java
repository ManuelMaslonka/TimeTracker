package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.GraphicsUtil;

import javax.swing.JLabel;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/** Plain text on at most two lines, the rest is replaced by three dots. */
final class WrappedLabel extends JLabel {
    WrappedLabel(String text) {
        putClientProperty("html.disable", true);
        setText(text);
        setForeground(Look.TEXT);
    }

    List<String> lines(int width) { return split(getText(), getFontMetrics(getFont()), width); }

    static List<String> split(String text, FontMetrics metrics, int width) {
        var lines = new ArrayList<String>();
        String rest = text.strip();
        if (metrics.stringWidth(rest) > width) {
            int end = rest.lastIndexOf(' ');
            while (end > 0 && metrics.stringWidth(rest.substring(0, end)) > width) end = rest.lastIndexOf(' ', end - 1);
            if (end > 0) {
                lines.add(rest.substring(0, end));
                rest = rest.substring(end + 1);
            }
        }
        lines.add(cut(rest, metrics, width));
        return lines;
    }

    private static String cut(String text, FontMetrics metrics, int width) {
        if (metrics.stringWidth(text) <= width) return text;
        int end = text.length();
        while (end > 0 && metrics.stringWidth(text.substring(0, end) + "…") > width) end--;
        return text.substring(0, end) + "…";
    }

    @Override protected void paintComponent(Graphics g) {
        GraphicsUtil.setupAntialiasing(g);
        g.setFont(getFont());
        g.setColor(getForeground());
        var metrics = g.getFontMetrics();
        boolean single = getHeight() < 2 * metrics.getHeight();
        var lines = single ? List.of(cut(getText(), metrics, getWidth())) : lines(getWidth());
        for (int i = 0; i < lines.size(); i++) g.drawString(lines.get(i), 0, i * metrics.getHeight() + metrics.getAscent());
    }
}
