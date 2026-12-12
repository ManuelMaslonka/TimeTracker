package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.domain.OfflineHolidayRules;
import com.maslonka.jiraworklog.i18n.Texts;
import com.maslonka.jiraworklog.infrastructure.NagerHoliday;
import java.time.LocalDate;
import java.util.stream.Collectors;

final class HolidayLabels {
    private HolidayLabels() {}

    static String name(LocalDate day) {
        if (day == null) return null;
        String country = WorkCapacitySettings.country();
        if (country.isEmpty()) return null;
        var data = new HolidayYear(country, day.getYear()).cached();
        if (data == null) {
            String key = fallback(country, day);
            return key == null ? null : Texts.text("holiday." + country.toLowerCase(java.util.Locale.ROOT) + "." + key);
        }
        String names = data.at(day).stream().map(item -> displayName(item, country)).distinct()
                .collect(Collectors.joining(" · "));
        return names.isEmpty() ? null : names;
    }

    static boolean dayOff(String country, LocalDate day) {
        if (country.isEmpty()) return false;
        var data = new HolidayYear(country, day.getYear()).cached();
        return data == null ? fallback(country, day) != null : data.at(day).stream().anyMatch(NagerHoliday::dayOff);
    }

    private static String fallback(String country, LocalDate day) {
        return OfflineHolidayRules.holidayKey(country, day);
    }

    private static String displayName(NagerHoliday item, String country) {
        String local = item.localName();
        return country.equalsIgnoreCase(Texts.locale().getLanguage()) && local != null && !local.isBlank()
                ? local : item.name();
    }
}
