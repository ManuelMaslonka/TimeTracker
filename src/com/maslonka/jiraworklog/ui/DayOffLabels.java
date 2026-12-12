package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.DayOff;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.i18n.Texts;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.stream.Collectors;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class DayOffLabels {
    private DayOffLabels() {}

    static String kind(DayOff.Kind kind) { return text("capacity.leave." + kind.name().toLowerCase(Locale.ROOT)); }
    static String length(DayOff.Length length) { return text("capacity.leave." + length.name().toLowerCase(Locale.ROOT)); }

    static String describe(DayOff day) {
        String duration = day.length() == DayOff.Length.CUSTOM
                ? new WorklogDuration(day.customMinutes() * 60L).exact() : length(day.length());
        return kind(day.kind()) + " · " + duration;
    }

    static String row(DayOff day) { return date(day.date()) + "  ·  " + describe(day); }

    static String date(LocalDate day) {
        return day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Texts.locale()));
    }

    static String forDate(LocalDate date) {
        if (date == null) return "";
        return DaysOffStorage.load().stream().filter(day -> day.date().equals(date))
                .map(DayOffLabels::describe).collect(Collectors.joining(" · "));
    }
}
