package com.maslonka.jiraworklog.ui;


import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import com.maslonka.jiraworklog.i18n.Texts;
import java.util.function.Supplier;

final class PeriodCalendar extends JPanel {
    private final transient DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", Texts.locale());
    private final JPanel grid = new JPanel(new GridLayout(7, 7, JBUI.scale(3), JBUI.scale(3)));
    private final JBLabel month = new JBLabel("", SwingConstants.CENTER);
    private final JBLabel date = new JBLabel();
    private LocalDate selected;
    private YearMonth visibleMonth;

    PeriodCalendar(LocalDate initial, WorklogPeriod.Mode mode, Supplier<LocalDate> systemDate) {
        this(initial, mode == WorklogPeriod.Mode.WEEK ? "this.week" : "this.month",
                () -> WorklogPeriod.current(mode, systemDate.get()).start());
    }

    PeriodCalendar(LocalDate initial, String resetLabel, Supplier<LocalDate> resetDate) {
        super(new BorderLayout(0, JBUI.scale(8)));
        selected = initial;
        visibleMonth = YearMonth.from(initial);

        add(PeriodCalendarControls.header(month, offset -> {
            visibleMonth = visibleMonth.plusMonths(offset);
            render();
        }), BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(PeriodCalendarControls.footer(date, resetLabel, () -> {
            selected = resetDate.get();
            visibleMonth = YearMonth.from(selected);
            render();
        }), BorderLayout.SOUTH);
        render();
    }

    LocalDate selected() { return selected; }

    private void render() {
        month.setText(visibleMonth.format(monthFormat));
        date.setText(selected.format(DateTimeFormatter.ofPattern("d. M. yyyy")));
        PeriodCalendarGrid.render(grid, visibleMonth, selected, day -> {
            selected = day;
            date.setText(day.format(DateTimeFormatter.ofPattern("d. M. yyyy")));
        });
    }
}
