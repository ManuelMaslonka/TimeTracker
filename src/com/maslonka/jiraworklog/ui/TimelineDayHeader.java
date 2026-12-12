package com.maslonka.jiraworklog.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.maslonka.jiraworklog.i18n.Texts;
import static com.maslonka.jiraworklog.ui.TimelineColors.*;

final class TimelineDayHeader {
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE d.M.", Texts.locale());
    JPanel create(LocalDate day, WorklogReport report, Color background) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GRID),
                JBUI.Borders.empty(3, 10)));
        var date = new JBLabel();
        date.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        panel.add(date);
        JBLabel label = new JBLabel();
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label);
        decorate(panel, day, report.total(day).seconds(), background);
        return panel;
    }

    void decorate(JPanel panel, LocalDate day, long logged, Color background) {
        var date = (JBLabel) panel.getComponent(0);
        var total = (JBLabel) panel.getComponent(1);
        var balance = TimesheetTotals.forDay(day, logged);
        total.setText(TimesheetTotals.duration(balance.accounted()));
        String breakdown = TimesheetTotals.breakdown(balance);
        total.setToolTipText(breakdown.isEmpty() ? null : breakdown);
        var marker = WorklogDayMarker.at(day);
        String annotation = marker.text();
        panel.setBackground(marker.background(headerBackground(day, background)));
        date.setIcon(marker.icon());
        date.setText(dateFormat.format(day) + (annotation.isEmpty() ? "" : " · " + annotation));
        date.setToolTipText(annotation.isEmpty() ? Texts.text("capacity.holidays") : annotation);
        panel.setToolTipText(date.getToolTipText());
    }

    private Color headerBackground(LocalDate day, Color background) {
        if (day.equals(LocalDate.now(WorklogPeriod.ZONE))) {
            return TODAY;
        }
        if (day.getDayOfWeek().getValue() >= DayOfWeek.SATURDAY.getValue()) {
            return WEEKEND;
        }
        return background;
    }

}
