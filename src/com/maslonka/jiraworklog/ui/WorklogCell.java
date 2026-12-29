package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

/** Hours of an issue on a day, or the sum of a day in the last row. */
final class WorklogCell extends DefaultTableCellRenderer {
    private static final Color HOURS = new JBColor(0xEEF0F7, 0x2A2B36);

    private final WorklogTableModel worklogs;
    private final transient WorklogCellHover hover;
    private final WorklogIssueCell issue = new WorklogIssueCell();
    private Color fill;
    private Color line;
    private double ratio;

    WorklogCell(WorklogTableModel worklogs, WorklogCellHover hover) {
        this.worklogs = worklogs;
        this.hover = hover;
        setHorizontalAlignment(CENTER);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        boolean totals = worklogs.isTotals(row);
        if (column == 0 && !totals) return issue.show(worklogs.report.issues().get(row), selected, focus);
        JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
        boolean day = worklogs.isDay(column);
        boolean empty = "".equals(value);
        boolean plus = hover.visibleAt(row, column);
        cell.setFont(table.getFont().deriveFont(day && !totals ? Font.PLAIN : Font.BOLD));
        cell.setHorizontalAlignment(column == 0 ? LEADING : CENTER);
        cell.setForeground(empty && !totals ? Look.MUTED : Look.TEXT);
        cell.setBackground(totals ? TimelineColors.PANEL : !WorklogDayMarker.at(day ? worklogs.day(column) : null).personal().isEmpty()
                ? TimelineColors.DAY_OFF : day && !WorklogColumn.isWeekend(worklogs, column) ? TimelineColors.SURFACE : TimelineColors.WEEKEND);
        cell.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID),
                JBUI.Borders.empty(0, column == 0 ? 10 : 2, day && totals ? 9 : 0, 2)));
        cell.setIcon(plus ? AllIcons.General.InlineAdd : null);
        cell.setText(plus ? "" : empty ? totals ? "0h" : "–" : value.toString());
        cell.setToolTipText(plus ? text("log.time.label") : empty ? null : value.toString());
        boolean chosen = selected && day && !totals;
        fill = chosen ? Look.SELECTED : day && !totals && !empty ? HOURS : null;
        line = chosen ? Look.KEY : null;
        ratio = -1;
        if (day && totals) {
            var balance = TimesheetTotals.forDay(worklogs.day(column), worklogs.durationAt(row, column).seconds());
            if (balance.target() > 0) ratio = (double) balance.accounted() / balance.target();
            String breakdown = TimesheetTotals.breakdown(balance);
            if (!breakdown.isEmpty()) cell.setToolTipText(breakdown);
        }
        WorklogPendingBorder.decorateCell(table, worklogs, cell, row, column);
        return cell;
    }

    @Override public boolean isOpaque() { return false; }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        int margin = JBUI.scale(5);
        int height = JBUI.scale(31);
        if (fill != null) Look.round(g, margin, (getHeight() - height) / 2, getWidth() - 2 * margin, height, fill, line);
        if (ratio >= 0) {
            int width = Math.min(JBUI.scale(45), getWidth() - 2 * margin);
            Look.bar(g, (getWidth() - width) / 2, getHeight() - JBUI.scale(16), width, JBUI.scale(3), ratio,
                    ratio >= 1 ? Look.GREEN : Look.AMBER);
        }
        super.paintComponent(g);
    }
}
