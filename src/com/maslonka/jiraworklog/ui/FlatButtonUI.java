package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

/** Paints the buttons of the plugin the same way in every theme. */
final class FlatButtonUI extends BasicButtonUI {
    enum Kind { OUTLINE, CHOICE, PLAIN, PRIMARY, SEGMENT, LINK }

    private final Kind kind;

    FlatButtonUI(Kind kind) { this.kind = kind; }

    @Override protected void installDefaults(AbstractButton button) {
        super.installDefaults(button);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setRolloverEnabled(true);
        // A click does not draw the focus ring, the Tab key still gets here.
        button.setRequestFocusEnabled(false);
        button.setIconTextGap(JBUI.scale(6));
        button.setForeground(kind == Kind.PRIMARY ? Color.WHITE : kind == Kind.LINK ? Look.KEY : Look.TEXT);
        button.setBorder(kind == Kind.LINK ? JBUI.Borders.empty() : JBUI.Borders.empty(5, 9));
        if (kind == Kind.PRIMARY) button.setFont(button.getFont().deriveFont(Font.BOLD));
    }

    @Override public Dimension getPreferredSize(JComponent component) {
        var size = super.getPreferredSize(component);
        if (kind != Kind.LINK) size.height = Math.max(size.height, JBUI.scale(kind == Kind.SEGMENT ? 25 : 28));
        return size;
    }

    @Override public Dimension getMinimumSize(JComponent component) { return component.getPreferredSize(); }

    @Override public void paint(Graphics g, JComponent component) {
        var button = (AbstractButton) component;
        var model = button.getModel();
        boolean hover = button.isEnabled() && (model.isRollover() || model.isPressed());
        int width = button.getWidth();
        int height = button.getHeight();
        Color focus = button.isFocusOwner() ? Look.KEY : null;
        switch (kind) {
            case OUTLINE, CHOICE -> Look.round(g, 0, 0, width, height, kind == Kind.CHOICE && model.isSelected() ? Look.SELECTED : hover ? Look.HOVER
                    : TimelineColors.PANEL, focus == null ? TimelineColors.GRID : focus);
            case PLAIN -> Look.round(g, 0, 0, width, height, hover ? Look.HOVER : null, focus);
            case SEGMENT -> Look.round(g, 0, 0, width, height, model.isSelected() ? Look.SELECTED : hover ? Look.HOVER : null, focus);
            case PRIMARY -> Look.round(g, 0, 0, width, height, !button.isEnabled() ? Look.TRACK
                    : hover ? new JBColor(0x467DEB, 0x467DEB) : Look.ACCENT, focus);
            case LINK -> {}
        }
        super.paint(g, component);
    }

    @Override protected void paintText(Graphics graphics, AbstractButton button, Rectangle area, String text) {
        var g = (Graphics2D) graphics;
        com.intellij.util.ui.GraphicsUtil.setupAntialiasing(g);
        boolean rollover = button.isEnabled() && button.getModel().isRollover();
        g.setColor(!button.isEnabled() ? com.intellij.util.ui.UIUtil.getLabelDisabledForeground()
                : kind == Kind.SEGMENT && !button.isSelected() ? Look.MUTED
                : kind == Kind.LINK && rollover ? Look.KEY : button.getForeground());
        var metrics = g.getFontMetrics();
        int y = area.y + metrics.getAscent();
        g.drawString(text, area.x, y);
        if (kind == Kind.LINK && (rollover || button.isFocusOwner())) g.drawLine(area.x, y + 1, area.x + metrics.stringWidth(text), y + 1);
    }
}
