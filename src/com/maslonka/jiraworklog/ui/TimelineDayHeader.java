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
        panel.setBackground(headerBackground(day, background));
        var date = new JBLabel(dateFormat.format(day));
        date.setForeground(JBColor.namedColor("Label.infoForeground", JBColor.GRAY));
        panel.add(date);
        var total = report.total(day);
        JBLabel label = new JBLabel(total.seconds() == 0 ? "0h" : total.exact());
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label);
        return panel;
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
