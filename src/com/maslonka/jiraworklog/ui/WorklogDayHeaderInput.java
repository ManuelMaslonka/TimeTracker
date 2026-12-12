package com.maslonka.jiraworklog.ui;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.function.Consumer;
import javax.swing.*;

final class WorklogDayHeaderInput {
    private WorklogDayHeaderInput() {}

    static void bindTable(WorklogTable table, Consumer<LocalDate> open) {
        var header = table.getTableHeader();
        header.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                int column = header.columnAtPoint(event.getPoint());
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1
                        && header.getCursor().getType() != Cursor.E_RESIZE_CURSOR && table.isDay(column)) {
                    open.accept(table.day(column));
                }
            }
        });
    }

    static void bindTimeline(JPanel panel, Runnable open) {
        var click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1) open.run();
            }
        };
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(click);
        for (var child : panel.getComponents()) child.addMouseListener(click);
    }
}
