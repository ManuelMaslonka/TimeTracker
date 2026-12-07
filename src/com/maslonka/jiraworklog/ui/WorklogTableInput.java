package com.maslonka.jiraworklog.ui;

import javax.swing.*;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

final class WorklogTableInput {
    private WorklogTableInput() {}

    static void bind(WorklogTable table, WorklogCellHover hover, BiConsumer<Integer, Integer> openDay) {
        var mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1) {
                    openDay.accept(table.rowAtPoint(event.getPoint()), table.columnAtPoint(event.getPoint()));
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                var issue = table.issueAt(row);
                table.setCursor((column == 0 && issue != null) || table.isWorklogCell(row, column)
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                boolean empty = issue != null && table.isWorklogCell(row, column)
                        && issue.entries().stream().noneMatch(entry -> entry.day().equals(table.day(column)));
                hover.update(row, column, empty);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hover.clearHover();
            }
        };
        table.addMouseListener(mouse);
        table.addMouseMotionListener(mouse);
        String action = "ris.tasks.openDay";
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), action);
        table.getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                openDay.accept(table.getSelectedRow(), table.getSelectedColumn());
            }
        });
    }

}
