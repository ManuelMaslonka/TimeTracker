package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.border.Border;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;

record WorklogPendingBorder(Border base) implements Border {
    static void decorateCell(javax.swing.JTable table, WorklogTableModel model, javax.swing.JLabel cell, int row, int column) {
        if (table.getClientProperty(PendingWorklog.class) instanceof java.util.List<?> queue && model.isDay(column) && !model.isTotals(row)
                && queue.stream().anyMatch(item -> item instanceof TimesheetPendingPreview.Write write
                && write.change().affects(model.report.issues().get(row).key(), model.day(column)))) {
            cell.setBorder(new WorklogPendingBorder(cell.getBorder()));
            cell.setToolTipText(com.maslonka.jiraworklog.i18n.Texts.text("saving.changes.to.jira"));
        }
    }

    @Override public Insets getBorderInsets(Component component) { return base.getBorderInsets(component); }
    @Override public boolean isBorderOpaque() { return false; }

    @Override public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
        base.paintBorder(component, graphics, x, y, width, height);
        var stripes = graphics.create(x, y, width, height);
        try {
            var tone = new JBColor(0x3569B1, 0x8BB7FB);
            stripes.setColor(new java.awt.Color(tone.getRed(), tone.getGreen(), tone.getBlue(), 55));
            for (int i = -height; i < width; i += JBUI.scale(8)) stripes.drawLine(i, height, i + height, 0);
        } finally {
            stripes.dispose();
        }
    }
}
