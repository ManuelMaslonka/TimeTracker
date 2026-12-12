package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.maslonka.jiraworklog.infrastructure.NagerHoliday;
import com.maslonka.jiraworklog.infrastructure.NagerHolidayClient;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

record HolidayYear(String country, int year) {
    private static final Map<HolidayYear, Optional<HolidayYearData>> CACHE = new java.util.HashMap<>();

    HolidayYearData cached() { return CACHE.computeIfAbsent(this, HolidayYear::read).orElse(null); }

    void save(List<NagerHoliday> holidays) {
        PropertiesComponent.getInstance().setValue(key(), NagerHolidayClient.encode(holidays));
        CACHE.put(this, Optional.of(index(holidays)));
    }

    private Optional<HolidayYearData> read() {
        String stored = PropertiesComponent.getInstance().getValue(key());
        if (stored == null) return Optional.empty();
        try { return Optional.of(index(NagerHolidayClient.decode(stored, country, year))); }
        catch (RuntimeException invalidCache) { return Optional.empty(); }
    }

    private String key() { return "jiraWorklog.holidayCalendar." + country + "." + year; }

    private static HolidayYearData index(List<NagerHoliday> holidays) {
        return new HolidayYearData(holidays.stream().filter(NagerHoliday::global)
                .collect(Collectors.groupingBy(item -> LocalDate.parse(item.date()))));
    }
}
