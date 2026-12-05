package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.WorklogPeriod;
import org.junit.Test;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class PeriodCalendarTest {
    @Test
    public void selectsADateAndResetsBasedOnTheSystemDate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LocalDate sunday = LocalDate.of(2026, 12, 6);
            LocalDate initial = LocalDate.of(2026, 10, 4);
            var week = new PeriodCalendar(initial, WorklogPeriod.Mode.WEEK, () -> sunday);
            assertEquals(initial, week.selected());
            button(week, "Nasledujúci mesiac").doClick(0);
            assertFalse(button(week, "2026-10-31").isEnabled());
            button(week, "2026-11-08").doClick(0);
            assertEquals(LocalDate.of(2026, 11, 8), week.selected());
            button(week, "Tento týždeň").doClick(0);
            assertEquals(LocalDate.of(2026, 11, 30), week.selected());

            var month = new PeriodCalendar(initial, WorklogPeriod.Mode.MONTH, () -> sunday);
            button(month, "Tento mesiac").doClick(0);
            assertEquals(LocalDate.of(2026, 12, 1), month.selected());
        });
    }

    private static AbstractButton button(Container root, String accessibleName) {
        return descendants(root).filter(AbstractButton.class::isInstance)
                .map(AbstractButton.class::cast)
                .filter(button -> accessibleName.equals(button.getAccessibleContext().getAccessibleName()))
                .findFirst().orElseThrow();
    }

    private static Stream<Component> descendants(Container root) {
        return Arrays.stream(root.getComponents()).flatMap(component -> component instanceof Container child
                ? Stream.concat(Stream.of(component), descendants(child)) : Stream.of(component));
    }
}
