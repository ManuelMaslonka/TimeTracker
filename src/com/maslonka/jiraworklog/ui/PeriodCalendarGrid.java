package com.maslonka.jiraworklog.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.function.Consumer;

final class PeriodCalendarGrid {
    private PeriodCalendarGrid() {}

    static void render(JPanel grid, YearMonth visibleMonth, LocalDate selected, Consumer<LocalDate> choose) {
        grid.removeAll();
        for (var dayOfWeek : java.time.DayOfWeek.values()) {
            grid.add(new JBLabel(dayOfWeek.getDisplayName(TextStyle.SHORT, Texts.locale()), SwingConstants.CENTER));
        }

        LocalDate first = visibleMonth.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var selection = new ButtonGroup();
        for (int i = 0; i < 42; i++) {
            LocalDate day = first.plusDays(i);
            JToggleButton cell = PluginButtons.toggle(Integer.toString(day.getDayOfMonth()), selected.equals(day));
            cell.setMargin(JBUI.insets(3, 5));
            cell.setEnabled(YearMonth.from(day).equals(visibleMonth));
            cell.getAccessibleContext().setAccessibleName(day.toString());
            selection.add(cell);
            cell.addActionListener(_ -> choose.accept(day));
            grid.add(cell);
        }
        grid.revalidate();
        grid.repaint();
    }
}
