package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.JBColor;
import java.awt.Color;
import java.time.LocalDate;
import javax.swing.Icon;

record WorklogDayMarker(String holiday, String personal) {
    private static final Color TIME_OFF = new JBColor(0xE9DEF8, 0x3D3055);
    private static final Color HOLIDAY = new JBColor(0xD9EEE8, 0x244640);
    static final WorklogDayMarker NONE = new WorklogDayMarker(null, "");

    static WorklogDayMarker at(LocalDate date) {
        return date == null ? NONE : new WorklogDayMarker(HolidayLabels.name(date), DayOffLabels.forDate(date));
    }

    Icon icon() {
        if (!personal.isEmpty()) return AllIcons.General.History;
        return holiday == null ? null : AllIcons.General.Information;
    }

    Color background(Color fallback) {
        if (!personal.isEmpty()) return TIME_OFF;
        return holiday == null ? fallback : HOLIDAY;
    }

    String text() {
        if (holiday == null) return personal;
        return personal.isEmpty() ? holiday : holiday + " · " + personal;
    }
}
