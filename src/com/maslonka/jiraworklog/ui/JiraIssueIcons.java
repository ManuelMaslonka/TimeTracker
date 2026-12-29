package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.util.ui.JBUI;

import javax.swing.Icon;
import java.awt.*;
import java.util.Locale;

/** A colored square with a white mark, the color is the same as in the timeline. */
final class JiraIssueIcons {
    static final Icon STATUS = AllIcons.Actions.ListChanges;
    private JiraIssueIcons() {}

    static Icon type(String type) { return new TypeIcon(type.toLowerCase(Locale.ROOT)); }

    private record TypeIcon(String type) implements Icon {
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            var g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g.translate(x, y);
                double scale = getIconWidth() / 15.0;
                g.scale(scale, scale);
                g.setColor(TimelineIssueTone.forType(type).edge());
                g.fillRoundRect(0, 0, 15, 15, 5, 5);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (type) {
                    case "bug" -> g.fillOval(4, 4, 7, 7);
                    case "story" -> g.drawPolyline(new int[]{5, 5, 10, 10, 7, 5}, new int[]{11, 4, 4, 11, 9, 11}, 6);
                    case "task", "epic", "sub-task", "subtask" -> g.drawPolyline(new int[]{4, 7, 11}, new int[]{8, 11, 4}, 3);
                    default -> {
                        g.drawLine(4, 6, 11, 6);
                        g.drawLine(4, 9, 9, 9);
                    }
                }
            } finally {
                g.dispose();
            }
        }
        @Override public int getIconWidth() { return JBUI.scale(15); }
        @Override public int getIconHeight() { return JBUI.scale(15); }
    }
}
