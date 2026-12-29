package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogReport;

import java.awt.Dimension;
import java.awt.Font;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogTableSetup {
    private WorklogTableSetup() {}

    static void configure(WorklogTable table, WorklogTableModel worklogs, WorklogCellHover hover) {
        table.setCellSelectionEnabled(true);
        table.setRowHeight(Math.max(JBUI.scale(26), table.getFontMetrics(table.getFont()).getHeight() + JBUI.scale(6)));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new WorklogCell(worklogs, hover));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new WorklogTableHeader(column -> WorklogColumn.heading(worklogs, column)));
        table.getAccessibleContext().setAccessibleName(text("timesheet"));
        table.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    }

    static void sizeColumns(WorklogTable table) {
        table.getColumnModel().getColumn(0).setPreferredWidth(JBUI.scale(135));
        sizeSummary(table);
        for (int i = 2; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(JBUI.scale(i == table.getColumnCount() - 1 ? 96 : 78));
        }
    }

    static void sizeSummary(WorklogTable table) {
        int width = table.getParent() instanceof javax.swing.JViewport viewport ? viewport.getWidth() : 0;
        var columns = table.getColumnModel();
        int available = width - columns.getColumn(0).getPreferredWidth() - JBUI.scale(82);
        var summary = columns.getColumn(1);
        int preferred = width == 0 ? JBUI.scale(320) : Math.clamp(available, JBUI.scale(76), JBUI.scale(320));
        if (summary.getPreferredWidth() != preferred) summary.setPreferredWidth(preferred);
    }

    static void sizeIssueKey(WorklogTable table, WorklogReport report) {
        var metric = table.getFontMetrics(table.getFont().deriveFont(Font.BOLD));
        int longest = report.issues().stream().mapToInt(issue -> metric.stringWidth(issue.key())).max().orElse(0);
        var keyColumn = table.getColumnModel().getColumn(0);
        int preferred = Math.min(JBUI.scale(225), longest + JBUI.scale(24) + AllIcons.FileTypes.Text.getIconWidth());
        keyColumn.setPreferredWidth(Math.max(keyColumn.getPreferredWidth(), preferred));
        sizeSummary(table);
    }
}
