package com.maslonka.jiraworklog.ui;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import com.maslonka.jiraworklog.i18n.Texts;
import java.time.temporal.TemporalAdjusters;
import java.util.function.Supplier;

final class PeriodCalendar extends JPanel {
    private final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("LLLL yyyy", Texts.locale());
    private final JPanel grid = new JPanel(new GridLayout(7, 7, JBUI.scale(3), JBUI.scale(3)));
    private final JBLabel month = new JBLabel("", SwingConstants.CENTER);
    private final JBLabel date = new JBLabel();
    private LocalDate selected;
    private YearMonth visibleMonth;

    PeriodCalendar(LocalDate initial, WorklogPeriod.Mode mode, Supplier<LocalDate> systemDate) {
        super(new BorderLayout(0, JBUI.scale(8)));
        selected = initial;
        visibleMonth = YearMonth.from(initial);

        JButton previous = navigation("‹", text("previous.month"), -1);
        JButton next = navigation("›", text("next.month"), 1);
        JPanel header = new JPanel(new BorderLayout());
        header.add(previous, BorderLayout.WEST);
        header.add(month, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);

        JButton reset = new JButton(mode == WorklogPeriod.Mode.WEEK ? text("this.week") : text("this.month"));
        reset.addActionListener(event -> {
            selected = WorklogPeriod.current(mode, systemDate.get()).start();
            visibleMonth = YearMonth.from(selected);
            render();
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEADING, JBUI.scale(7), 0));
        footer.add(reset);
        footer.add(date);
        add(footer, BorderLayout.SOUTH);
        render();
    }

    LocalDate selected() { return selected; }

    private JButton navigation(String text, String description, int offset) {
        JButton button = new JButton(text);
        button.setToolTipText(description);
        button.getAccessibleContext().setAccessibleName(description);
        button.addActionListener(event -> {
            visibleMonth = visibleMonth.plusMonths(offset);
            render();
        });
        return button;
    }

    private void render() {
        month.setText(visibleMonth.format(MONTH));
        date.setText(selected.format(DateTimeFormatter.ofPattern("d. M. yyyy")));
        grid.removeAll();
        for (var dayOfWeek : java.time.DayOfWeek.values()) {
            grid.add(new JBLabel(dayOfWeek.getDisplayName(TextStyle.SHORT, Texts.locale()), SwingConstants.CENTER));
        }

        LocalDate first = visibleMonth.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var selection = new ButtonGroup();
        for (int i = 0; i < 42; i++) {
            LocalDate day = first.plusDays(i);
            JToggleButton cell = new JToggleButton(Integer.toString(day.getDayOfMonth()), selected.equals(day));
            cell.setMargin(JBUI.insets(3, 5));
            cell.setEnabled(YearMonth.from(day).equals(visibleMonth));
            cell.getAccessibleContext().setAccessibleName(day.toString());
            selection.add(cell);
            cell.addActionListener(event -> {
                selected = day;
                date.setText(day.format(DateTimeFormatter.ofPattern("d. M. yyyy")));
            });
            grid.add(cell);
        }
        grid.revalidate();
        grid.repaint();
    }
}
