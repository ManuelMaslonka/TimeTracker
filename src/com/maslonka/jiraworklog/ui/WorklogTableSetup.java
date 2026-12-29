package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import java.awt.Dimension;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTableSetup {
    private WorklogTableSetup() {}

    static void configure(WorklogTable table, WorklogTableModel worklogs, WorklogCellHover hover) {
        table.setCellSelectionEnabled(true);
        table.setRowHeight(Math.max(JBUI.scale(48), 2 * table.getFontMetrics(table.getFont()).getHeight() + JBUI.scale(12)));
        table.setBackground(TimelineColors.SURFACE);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new WorklogCell(worklogs, hover));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new WorklogTableHeader(column -> WorklogColumn.heading(worklogs, column)));
        table.getAccessibleContext().setAccessibleName(text("timesheet"));
        table.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    }

    /** The days share the width, the issue takes what is left up to a comfortable size. */
    static void sizeColumns(WorklogTable table) {
        int width = table.getParent() instanceof javax.swing.JViewport viewport ? viewport.getWidth() : 0;
        var columns = table.getColumnModel();
        int days = columns.getColumnCount() - 2;
        int total = JBUI.scale(80);
        int smallest = JBUI.scale(width < JBUI.scale(520) ? 150 : 220);
        int issue = width == 0 ? JBUI.scale(280) : Math.clamp(width - total - (long) days * JBUI.scale(77), smallest, JBUI.scale(280));
        columns.getColumn(0).setPreferredWidth(issue);
        columns.getColumn(days + 1).setPreferredWidth(total);
        int space = width - issue - total;
        for (int i = 0; i < days; i++) {
            int share = space / days + (i < space % days ? 1 : 0);
            columns.getColumn(i + 1).setPreferredWidth(Math.max(JBUI.scale(66), share));
        }
    }
}
